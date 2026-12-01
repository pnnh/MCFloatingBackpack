package pnnh.mcfloatingbackpack.network;

import java.util.Optional;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import pnnh.mcfloatingbackpack.MCFloatingBackpack;
import pnnh.mcfloatingbackpack.compat.NetworkStorageBridges;
import pnnh.mcfloatingbackpack.diag.DiagLog;
import pnnh.mcfloatingbackpack.compat.ServerCompatGate.Action;
import pnnh.mcfloatingbackpack.compat.ServerCompatDenials;
import pnnh.mcfloatingbackpack.inventory.BackpackInventory;
import pnnh.mcfloatingbackpack.inventory.identity.BackpackGate;
import pnnh.mcfloatingbackpack.inventory.BackpackRef;
import pnnh.mcfloatingbackpack.inventory.ContainerMenuAccess;
import pnnh.mcfloatingbackpack.inventory.ItemStackTransferOps;
import pnnh.mcfloatingbackpack.inventory.OpenContainerDelivery;
import pnnh.mcfloatingbackpack.inventory.QuickTransferLogic;
import pnnh.mcfloatingbackpack.inventory.QuickTransferRequest;
import pnnh.mcfloatingbackpack.inventory.creative.CreativeInventorySync;
import pnnh.mcfloatingbackpack.inventory.QuickTransferRequest.Direction;
import pnnh.mcfloatingbackpack.inventory.QuickTransferRequest.Holder;
import pnnh.mcfloatingbackpack.inventory.combined.AllAddressing;
import pnnh.mcfloatingbackpack.inventory.combined.AllContext;
import pnnh.mcfloatingbackpack.inventory.combined.AllRequestRules;
import pnnh.mcfloatingbackpack.inventory.combined.BackpackSlots;
import pnnh.mcfloatingbackpack.inventory.combined.PanelTargets;
import pnnh.mcfloatingbackpack.inventory.combined.SlotAccess;
import pnnh.mcfloatingbackpack.inventory.tags.ItemTags;
import pnnh.mcfloatingbackpack.inventory.tags.KeepTransfer;

/**
 * Client request to quick-transfer stacks between the player's inventory (indices 0-35) and the
 * open floating backpack (011). {@code slots} are indices on the <em>source</em> side. The server
 * validates everything and re-resolves the backpack itself; nothing here is trusted.
 */
public record BackpackQuickTransferPayload(byte direction, int[] slots, int epoch) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BackpackQuickTransferPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(MCFloatingBackpack.MOD_ID, "quick_transfer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BackpackQuickTransferPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeByte(payload.direction());
                        buf.writeVarInt(payload.epoch());
                        buf.writeVarInt(payload.slots().length);
                        for (int slot : payload.slots()) {
                            buf.writeVarInt(slot);
                        }
                    },
                    buf -> {
                        byte direction = buf.readByte();
                        int epoch = buf.readVarInt();
                        int count = buf.readVarInt();
                        if (count < 0 || count > AllAddressing.MAX_MEMBERS * QuickTransferRequest.MAX_BACKPACK_SLOTS) {
                            throw new DecoderException("quick transfer slot count out of range: " + count);
                        }
                        int[] slots = new int[count];
                        for (int i = 0; i < count; i++) {
                            slots[i] = buf.readVarInt();
                        }
                        return new BackpackQuickTransferPayload(direction, slots, epoch);
                    });

    public static BackpackQuickTransferPayload of(Direction direction, int[] slots) {
        return of(direction, slots, 0);
    }

    /** 066: {@code epoch} is 0 on a single backpack's tab; on the "all" tab its epoch (the backpack side's slots are then flat cell numbers). */
    public static BackpackQuickTransferPayload of(Direction direction, int[] slots, int epoch) {
        return new BackpackQuickTransferPayload(direction.toByte(), slots, epoch);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(BackpackQuickTransferPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            // 066: on the "all" tab the backpack side is the flat grid of all the members
            if (PanelTargets.inAll(player)) {
                handleAll(payload, player);
                return;
            }
            if (!AllRequestRules.epochOk(false, 0, payload.epoch())) {
                return;
            }
            // The server has no "panel is open" state (BackpackClickPayload's flag is client-reported),
            // so what can be checked is that a usable backpack exists on this player right now.
            BackpackRef ref = PanelTargets.resolve(player);
            if (ref == null || !ref.stillValid(player)) {
                BackpackNetwork.sendSession(player, false, null);
                return;
            }
            // Same precondition as vanilla shift-click: nothing may be held on the cursor.
            if (!player.containerMenu.getCarried().isEmpty()) {
                return;
            }
            // 026: every request into a backpack goes through the registry first.
            BackpackInventory backpack = BackpackGate.acquireForPanel(player, ref).orElse(null);
            if (backpack == null) {
                BackpackNetwork.sendSession(player, false, null);
                return;
            }
            Direction direction = Direction.fromByte(payload.direction());
            DiagLog.record(player.getUUID(), "quick transfer " + direction + " slots=" + (payload.slots() == null ? 0 : payload.slots().length)
                    + " hand=" + DiagLog.stack(player.getMainHandItem()));
            if (!QuickTransferRequest.validate(direction, payload.slots(), backpack.size())) {
                return;
            }

            if (direction == Direction.TO_BACKPACK) {
                int protectedIndex = QuickTransferRequest.protectedInventoryIndex(
                        holderOf(ref), ref.invIndex(), player.getInventory().selected);
                pnnh.mcfloatingbackpack.inventory.nesting.BackpackNesting.tell(
                        player, inventoryToBackpack(player.getInventory(), backpack, payload.slots(), protectedIndex));
            } else {
                backpackOut(player, backpack, payload.slots());
            }

            ref.saveInventory(player, backpack);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            // 029: the creative inventory's item tab ignores single-slot updates; send the whole inventory.
            CreativeInventorySync.afterInventoryChange(player);
            BackpackNetwork.sendFullSync(player, ref);
        });
    }

    /** 066: a quick transfer between the player's inventory and the "all" grid. */
    private static void handleAll(BackpackQuickTransferPayload payload, ServerPlayer player) {
        if (!player.containerMenu.getCarried().isEmpty()) {
            return;
        }
        AllContext context = AllContext.begin(player, payload.epoch());
        if (context == null) {
            return;
        }
        Direction direction = Direction.fromByte(payload.direction());
        DiagLog.record(player.getUUID(), "all quick transfer " + direction + " slots=" + (payload.slots() == null ? 0 : payload.slots().length));
        if (!QuickTransferRequest.validate(
                direction, payload.slots(), context.addressing().total(), AllAddressing.MAX_MEMBERS * QuickTransferRequest.MAX_BACKPACK_SLOTS)) {
            return;
        }
        if (direction == Direction.TO_BACKPACK) {
            // a backpack in the inventory is never put into one (064), so there is no slot of the inventory to protect from itself
            pnnh.mcfloatingbackpack.inventory.nesting.BackpackNesting.tell(
                    player, inventoryToBackpack(player.getInventory(), context::insertIntoMain, payload.slots(), -1));
        } else {
            // 071: each flat cell uses that member backpack's own tags
            backpackOut(player, context.slots(), payload.slots(), context::keepBlocksQuickOut);
        }
        context.finish();
        player.containerMenu.broadcastChanges();
        CreativeInventorySync.afterInventoryChange(player);
    }

    private static Holder holderOf(BackpackRef ref) {
        // 032: anything worn (the chest, later an accessories mod's back slot) is not in inventory 0-35, so there is no index to protect.
        if (ref.source().isWorn()) {
            return Holder.CHEST;
        }
        return switch (ref.source()) {
            case MAIN_HAND -> Holder.MAIN_HAND;
            case OFF_HAND -> Holder.OFF_HAND;
            default -> Holder.INVENTORY;
        };
    }

    private static int[] ascending(int count) {
        int[] order = new int[count];
        for (int i = 0; i < count; i++) {
            order[i] = i;
        }
        return order;
    }

    /** Player inventory indices -> backpack slots. The backpack item itself is never moved. */
    static pnnh.mcfloatingbackpack.inventory.nesting.NestingRules.Verdict inventoryToBackpack(
            Inventory inventory, BackpackInventory backpack, int[] sources, int protectedIndex) {
        return inventoryToBackpack(inventory, backpack::insertIntoMain, sources, protectedIndex);
    }

    /** 066: the same into anything that takes a stack and returns what it did not take (a backpack, or the members of the "all" tab). */
    static pnnh.mcfloatingbackpack.inventory.nesting.NestingRules.Verdict inventoryToBackpack(
            Inventory inventory, java.util.function.UnaryOperator<ItemStack> insertIntoMain, int[] sources, int protectedIndex) {
        pnnh.mcfloatingbackpack.inventory.nesting.NestingRules.Verdict refusedNesting =
                pnnh.mcfloatingbackpack.inventory.nesting.NestingRules.Verdict.OK;
        for (int index : sources) {
            if (index == protectedIndex) {
                continue;
            }
            ItemStack stack = inventory.getItem(index);
            if (stack.isEmpty()) {
                continue;
            }
            // 064: a floating backpack (or an item with one inside) stays where it is; the player is told once per request.
            if (pnnh.mcfloatingbackpack.inventory.nesting.BackpackNesting.isRisky(stack)) {
                refusedNesting = pnnh.mcfloatingbackpack.inventory.nesting.BackpackNesting.check(stack);
                continue;
            }
            // 035: into the rows that take the stack first, then into the tier capacity's cells.
            inventory.setItem(index, insertIntoMain.apply(stack));
        }
        return refusedNesting;
    }

    /**
     * Backpack slots -> out of the backpack (012). With a container open (a menu that has slots beyond
     * the player's own inventory) each stack goes into that container by the menu's own shift-click
     * rule; otherwise it goes to the player inventory as in 011. Whatever does not fit stays in the
     * backpack.
     */
    static void backpackOut(ServerPlayer player, BackpackInventory backpack, int[] sources) {
        // 071: skip item types tagged keep on this backpack
        backpackOut(player, new BackpackSlots(backpack), sources, (index, stack) -> keepBlocks(backpack.tags(), stack));
    }

    /** 066: the same out of any list of cells (a backpack's main area, or the flat grid of the "all" tab). */
    static void backpackOut(ServerPlayer player, SlotAccess<ItemStack> backpack, int[] sources) {
        backpackOut(player, backpack, sources, (index, stack) -> false);
    }

    /**
     * @param skipKeep 071: when true for a source cell, that cell is left alone (Ctrl out skipped); inbound is unaffected
     */
    static void backpackOut(
            ServerPlayer player,
            SlotAccess<ItemStack> backpack,
            int[] sources,
            java.util.function.BiPredicate<Integer, ItemStack> skipKeep) {
        if (!ContainerMenuAccess.hasOpenContainer(player)) {
            backpackToInventory(player.getInventory(), backpack, sources, skipKeep);
            return;
        }
        if (!ServerCompatDenials.allows(player, player.containerMenu, Action.DELIVER_TO_CONTAINER)) {
            return;
        }
        ContainerMenuAccess menu = new ContainerMenuAccess(player);
        for (int index : sources) {
            ItemStack stack = backpack.get(index);
            if (stack.isEmpty() || skipKeep.test(index, stack)) {
                continue;
            }
            // 058: a mod whose network is not made of slots (Integrated Terminals) may take the stack by its own way; when none does, the
            // generic path below runs, as before.
            Optional<ItemStack> viaBridge = NetworkStorageBridges.tryInsert(player, player.containerMenu, stack);
            if (viaBridge.isPresent()) {
                backpack.set(index, viaBridge.get());
                continue;
            }
            OpenContainerDelivery.Result<ItemStack> result =
                    OpenContainerDelivery.deliver(ItemStackTransferOps.INSTANCE, menu, stack);
            backpack.set(index, result.leftover());
            if (result.error() != null) {
                MCFloatingBackpack.LOGGER.error(
                        "Quick transfer into open container threw (menu {}, item {}); items in the temporary slot were taken back",
                        menu.menu().getClass().getName(),
                        stack.getItem(),
                        result.error());
            }
            if (result.conserved() && result.absorbed() > 0) {
                // 063: a network terminal (AE2 ME, ...) put them into its network, outside every menu slot. Not a problem.
                MCFloatingBackpack.LOGGER.debug(
                        "Quick transfer into open container: {} of {} {} went outside the menu slots (menu {})",
                        result.absorbed(),
                        stack.getCount(),
                        stack.getItem(),
                        menu.menu().getClass().getName());
            }
            if (!result.conserved()) {
                MCFloatingBackpack.LOGGER.error(
                        "Quick transfer into open container changed the item total (menu {}, item {}, delivered {}, left over {})",
                        menu.menu().getClass().getName(),
                        stack.getItem(),
                        stack.getCount(),
                        result.leftover().getCount());
            }
        }
    }

    /**
     * Backpack slots -> player inventory indices 0-35. Written against {@code Inventory.getItem/setItem}
     * on purpose: {@code Inventory.add} discards what does not fit for players with infinite materials.
     */
    static void backpackToInventory(Inventory inventory, BackpackInventory backpack, int[] sources) {
        backpackToInventory(inventory, new BackpackSlots(backpack), sources, (index, stack) -> keepBlocks(backpack.tags(), stack));
    }

    static void backpackToInventory(Inventory inventory, SlotAccess<ItemStack> backpack, int[] sources) {
        backpackToInventory(inventory, backpack, sources, (index, stack) -> false);
    }

    static void backpackToInventory(
            Inventory inventory,
            SlotAccess<ItemStack> backpack,
            int[] sources,
            java.util.function.BiPredicate<Integer, ItemStack> skipKeep) {
        int[] targets = ascending(QuickTransferRequest.INVENTORY_SLOTS);
        for (int index : sources) {
            ItemStack stack = backpack.get(index);
            if (stack.isEmpty() || skipKeep.test(index, stack)) {
                continue;
            }
            ItemStack rest = QuickTransferLogic.moveInto(
                    ItemStackTransferOps.INSTANCE, stack, targets, inventory::getItem, (s, i) -> inventory.setItem(i, s));
            backpack.set(index, rest);
        }
    }

    /** 071: whether this stack's item type carries {@link KeepTransfer#TAG} in {@code tags}. */
    static boolean keepBlocks(ItemTags tags, ItemStack stack) {
        if (stack.isEmpty() || tags == null) {
            return false;
        }
        return KeepTransfer.blocksQuickOut(
                tags.tagsOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }
}
