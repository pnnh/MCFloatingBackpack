package pnnh.mcfloatingbackpack.client.panel;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

import pnnh.mcfloatingbackpack.client.creative.CreativeCursorClient;
import pnnh.mcfloatingbackpack.client.FloatingPanelEvents;
import pnnh.mcfloatingbackpack.client.snapshot.SnapshotClient;
import pnnh.mcfloatingbackpack.client.panel.pickup.PickupPanelInput;
import pnnh.mcfloatingbackpack.client.panel.pickup.PickupPanelState;
import pnnh.mcfloatingbackpack.client.panel.search.SearchInput;
import pnnh.mcfloatingbackpack.client.panel.search.SearchState;
import pnnh.mcfloatingbackpack.client.panel.tags.TagOverviewState;
import pnnh.mcfloatingbackpack.client.panel.tags.TagPanelInput;
import pnnh.mcfloatingbackpack.client.panel.tags.TagPanelState;
import pnnh.mcfloatingbackpack.client.panel.trash.TrashConfirmInput;
import pnnh.mcfloatingbackpack.client.panel.jukebox.JukeboxPanelInput;
import pnnh.mcfloatingbackpack.client.panel.jukebox.JukeboxPanelState;
import pnnh.mcfloatingbackpack.client.panel.trash.TrashPanelInput;
import pnnh.mcfloatingbackpack.client.panel.trash.TrashPanelState;
import pnnh.mcfloatingbackpack.compat.ContainerScreenCompat;
import pnnh.mcfloatingbackpack.inventory.BackpackRef;
import pnnh.mcfloatingbackpack.inventory.PanelArea;
import pnnh.mcfloatingbackpack.inventory.ToolAreaRules;
import pnnh.mcfloatingbackpack.item.ModItems;
import pnnh.mcfloatingbackpack.item.TankItem;
import pnnh.mcfloatingbackpack.tank.TankPlacement;
import pnnh.mcfloatingbackpack.network.BackpackClickPayload;
import pnnh.mcfloatingbackpack.network.BackpackSortPayload;

/**
 * Hit-testing, panel drag, and slot clicks for the floating backpack.
 */
@OnlyIn(Dist.CLIENT)
public final class FloatingPanelInput {
    private static final ConsumedPressTracker PRESSES = new ConsumedPressTracker();

    private FloatingPanelInput() {
    }

    /** A press taken outside {@link #onMouseButton} (quick transfer on a screen slot): swallow its release too. */
    public static void markPressConsumed(int button) {
        PRESSES.press(button);
    }

    /** Call when a mouse event arrives while the panel is hidden: forget any presses it had swallowed. */
    public static void resetPressTracking() {
        PRESSES.clear();
        TrashPanelInput.resetTracking();
    }

    /**
     * @return true if the event should be consumed (cancelled)
     */
    public static boolean onMouseButton(int button, int action, double mouseX, double mouseY) {
        if (!FloatingPanelState.get().isVisible()) {
            PRESSES.clear();
            TrashPanelInput.resetTracking();
            return false;
        }
        // 021: where a press went down decides whether its release on the trash can panel is a drop.
        if (action == GLFW.GLFW_PRESS) {
            TrashPanelInput.notePress(button, mouseX, mouseY);
        }
        boolean consumed = dispatchMouseButton(button, action, mouseX, mouseY);
        if (action == GLFW.GLFW_PRESS) {
            if (consumed) {
                PRESSES.press(button);
            }
            return consumed;
        }
        if (action == GLFW.GLFW_RELEASE) {
            // A release is swallowed only if its press was (or it ends a drag/scroll/resize, which
            // can only start from a swallowed press). Never because the cursor merely sits over the
            // panel: the panel can open between press and release, and swallowing that release
            // leaves the game thinking the button is still held.
            return PRESSES.release(button) || consumed;
        }
        return consumed;
    }

    private static boolean dispatchMouseButton(int button, int action, double mouseX, double mouseY) {
        FloatingPanelState state = FloatingPanelState.get();
        boolean isRight = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
        // 022: while a confirmation dialog is up every press, of any button, anywhere, goes to it first.
        if (state.isVisible() && action == GLFW.GLFW_PRESS && TrashConfirmInput.onPress(button, mouseX, mouseY)) {
            return true;
        }
        if (!state.isVisible() || (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && !isRight)) {
            return false;
        }

        if (action == GLFW.GLFW_PRESS) {
            // 018: a press anywhere but on the tag panel itself takes the focus away from its text box.
            if (TagPanelState.get().isEditing()
                    && !ClientBackpackView.get().layout().rect(PanelArea.MAIN).contains(mouseX, mouseY)) {
                TagPanelState.get().stopEditing();
            }
            // 025: and for the tag overview's filter box.
            if (TagOverviewState.get().isFilterEditing()
                    && !ClientBackpackView.get().layout().rect(PanelArea.MAIN).contains(mouseX, mouseY)) {
                TagOverviewState.get().stopFilterEditing();
            }
            // 024: and the same for the pickup blacklist page's text box.
            if (PickupPanelState.get().isEditing()
                    && !ClientBackpackView.get().layout().rect(PanelArea.MAIN).contains(mouseX, mouseY)) {
                PickupPanelState.get().stopEditing();
            }
            // 042: a press anywhere but in the search box takes the keyboard away from it (its text and results stay).
            SearchInput.loseFocusIfOutside(state, mouseX, mouseY);
            // 065: the combined bars lie above the panel's rectangle; a press on them is claimed here (a tab is chosen)
            if (pnnh.mcfloatingbackpack.client.panel.combined.CombinedBarInput.onPress(button, mouseX, mouseY)) {
                return true;
            }
            // 065: while the combined panel waits for the contents of a tab just chosen, the panel shows the previous one: a press on it would
            // reach the backpack of the new one, so it is taken and does nothing
            if (pnnh.mcfloatingbackpack.client.panel.combined.ClientCombinedState.get().blocksRequests() && state.contains(mouseX, mouseY)) {
                return true;
            }
            // 021: the trash can panel lies outside the floating panel's rectangle; a press on it is claimed here.
            if (TrashPanelInput.onPress(button, mouseX, mouseY)) {
                return true;
            }
            // 053: and so does the player page of the mobile jukebox, which hangs at the same place.
            if (JukeboxPanelInput.onPress(button, mouseX, mouseY)) {
                return true;
            }
            // 042: the magnifier, the clear button and the box itself come before the snapshot and close buttons and the drag
            // bar: a press in the box places the caret, it never drags the panel.
            if (!isRight && SearchInput.onPress(state, mouseX, mouseY)) {
                return true;
            }
            // 047: the sort button, left of the magnifier; the open search box has taken its place then. A press is taken even when it
            // cannot be used (something is held), so it never falls through to the drag bar.
            if (!isRight && !SearchState.get().isOpen() && state.hitsSortButton(mouseX, mouseY)) {
                sortBackpack();
                return true;
            }
            // Close button and resize handle sit on/inside the drag bar and body respectively, so
            // they must be checked before those broader hit tests claim the press first.
            // 031: the snapshot button, left of the close button, opens the snapshot window (the panel is hidden meanwhile, then back as it was).
            if (!isRight && state.hitsSnapshotButton(mouseX, mouseY)) {
                SnapshotClient.open();
                return true;
            }
            if (!isRight && state.hitsCloseButton(mouseX, mouseY)) {
                FloatingPanelEvents.closePanel();
                return true;
            }
            if (!isRight && state.hitsResizeHandle(mouseX, mouseY)) {
                state.beginResize((int) mouseX, (int) mouseY);
                return true;
            }
            // Dragging the panel stays left-button-only, but any press over the
            // panel must still be consumed so it can't leak through to whatever real screen sits
            // underneath the overlay.
            if (!isRight && state.hitsDragBar(mouseX, mouseY)) {
                state.beginDrag((int) mouseX, (int) mouseY);
                return true;
            }
            // 016: a press on a slot of one of the three tool areas. They only do plain clicks: a Shift or Ctrl
            // press is swallowed (Shift belongs to the main area's selection, Ctrl to its transfers), a press
            // while a main-area drag is under way does nothing, and otherwise the click goes out at once -
            // no deferred settling, no selection change, no quick transfer.
            PanelLayout.Hit toolHit = ClientBackpackView.get().layout().hit(mouseX, mouseY);
            if (toolHit != null && toolHit.area().isTool()) {
                if (Screen.hasShiftDown() || Screen.hasControlDown() || PanelDragInput.isActive()) {
                    return true;
                }
                // 018: a plain left click with an empty cursor on a tag manager in the function area opens or closes
                // the tag panel instead of picking it up; the right button still picks it up. Anywhere else it is an
                // ordinary item.
                // 021: the same for a trash can in the right area, which opens or closes the trash can panel.
                if (!isRight
                        && toolHit.area() == PanelArea.RIGHT
                        && FloatingPanelRenderer.cursorStack(Minecraft.getInstance()).isEmpty()
                        && ClientBackpackView.get().getToolStack(toolHit.area(), toolHit.index())
                                .is(ModItems.TRASH_CAN.get())) {
                    JukeboxPanelState.get().collapse();
                    TrashPanelState.get().toggle();
                    return true;
                }
                // 053: the same for a mobile jukebox in the right area, which opens or closes the player page; the two pages hang at the
                // same place, so opening one closes the other.
                if (!isRight
                        && toolHit.area() == PanelArea.RIGHT
                        && FloatingPanelRenderer.cursorStack(Minecraft.getInstance()).isEmpty()
                        && ClientBackpackView.get().getToolStack(toolHit.area(), toolHit.index())
                                .is(ModItems.MOBILE_JUKEBOX.get())) {
                    TrashPanelState.get().collapse();
                    JukeboxPanelState.get().toggle();
                    return true;
                }
                // 065: the mobile tools belong to the backpack the B key opens; the combined panel on another one has them dead
                if (!isRight
                        && toolHit.area() == PanelArea.RIGHT
                        && pnnh.mcfloatingbackpack.client.panel.combined.ClientCombinedState.get().toolsDisabled()
                        && isMobileTool(ClientBackpackView.get().getToolStack(toolHit.area(), toolHit.index()))) {
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player != null) {
                        minecraft.player.displayClientMessage(
                                net.minecraft.network.chat.Component.translatable("gui.mcfloatingbackpack.tools_active_only"), true);
                    }
                    return true;
                }
                // 054: the same for a mobile crafting table, which has no page: the click asks the server for a vanilla crafting screen
                // (clicking again closes it).
                if (!isRight
                        && toolHit.area() == PanelArea.RIGHT
                        && FloatingPanelRenderer.cursorStack(Minecraft.getInstance()).isEmpty()
                        && ClientBackpackView.get().getToolStack(toolHit.area(), toolHit.index())
                                .is(ModItems.MOBILE_CRAFTING_TABLE.get())) {
                    PacketDistributor.sendToServer(new pnnh.mcfloatingbackpack.network.OpenToolPayload(
                            pnnh.mcfloatingbackpack.tool.MobileTool.CRAFTING_TABLE.id()));
                    return true;
                }
                // 055: and the mobile furnace
                if (!isRight
                        && toolHit.area() == PanelArea.RIGHT
                        && FloatingPanelRenderer.cursorStack(Minecraft.getInstance()).isEmpty()
                        && ClientBackpackView.get().getToolStack(toolHit.area(), toolHit.index())
                                .is(ModItems.MOBILE_FURNACE.get())) {
                    PacketDistributor.sendToServer(new pnnh.mcfloatingbackpack.network.OpenToolPayload(
                            pnnh.mcfloatingbackpack.tool.MobileTool.FURNACE.id()));
                    return true;
                }
                if (!isRight
                        && toolHit.area() == PanelArea.BOTTOM
                        && FloatingPanelRenderer.cursorStack(Minecraft.getInstance()).isEmpty()
                        && ClientBackpackView.get().getToolStack(toolHit.area(), toolHit.index())
                                .is(ModItems.TAG_MANAGER.get())) {
                    TagPanelState.get().toggle();
                    return true;
                }
                // 024: a plain left click with an empty cursor on an auto pickup in the left area opens or closes the
                // blacklist page instead of picking it up; the right button still picks it up.
                if (!isRight
                        && toolHit.area() == PanelArea.LEFT
                        && FloatingPanelRenderer.cursorStack(Minecraft.getInstance()).isEmpty()
                        && ClientBackpackView.get().getToolStack(toolHit.area(), toolHit.index())
                                .is(ModItems.AUTO_PICKUP.get())) {
                    PickupPanelState.get().toggle();
                    return true;
                }
                // 021: the right area takes one trash can and the bottom area one tag manager. The server decides; this
                // only spares the round trip and says why nothing happened.
                if (refusedByLimit(toolHit.area(), toolHit.index())) {
                    return true;
                }
                sendClick(toolHit.area(), toolHit.index(), isRight);
                return true;
            }
            // 018: while the tag panel covers the main area it takes every press there, and the main area's own
            // gestures (selection, quick transfer, drag) never see it.
            if (TagPanelState.get().isOpen()
                    && ClientBackpackView.get().layout().rect(PanelArea.MAIN).contains(mouseX, mouseY)) {
                return TagPanelInput.onMainPress(button, mouseX, mouseY);
            }
            // 024: the same for the pickup blacklist page.
            if (PickupPanelState.get().isOpen()
                    && ClientBackpackView.get().layout().rect(PanelArea.MAIN).contains(mouseX, mouseY)) {
                return PickupPanelInput.onMainPress(button, mouseX, mouseY);
            }
            int slot = PanelSlots.indexAt(state, mouseX, mouseY);
            // The last reflowed row can run past the backpack's real slot count once visibleCols
            // no longer evenly divides its capacity; indexAt only knows the virtual grid, so the
            // real bound has to be checked here before trusting the index.
            if (slot >= 0 && slot < ClientBackpackView.get().slotCount()) {
                // 014: Shift selects slots, and any ordinary click clears the selection first. Runs before
                // everything else so a Shift press never reaches the click paths below.
                if (PanelSelectionInput.beginFromPanel(slot, isRight, mouseX, mouseY)) {
                    return true;
                }
                // 011: Ctrl+left-click/drag moves stacks to the player's inventory. Works with any
                // screen open (or none): the target is the real Inventory, not a third-party menu.
                if (!isRight && QuickTransferInput.beginFromPanel(slot, mouseX, mouseY)) {
                    return true;
                }
                // 013: a second button pressed while a drag is under way does nothing (and is swallowed).
                if (PanelDragInput.isActive()) {
                    return true;
                }
                // 013: with an item on the cursor the click waits for the release, so dragging over
                // several slots can distribute it; with an empty cursor the pickup happens at once and
                // dragging on collects same-kind items.
                if (PanelDragInput.beginFromPanel(slot, isRight, mouseX, mouseY)) {
                    return true;
                }
                sendClick(slot, isRight);
                return true;
            }
            if (state.hitsBody(mouseX, mouseY) || state.contains(mouseX, mouseY)) {
                return true;
            }
            return false;
        }

        // 021: a drag that ends on the trash can panel drops the cursor stack into it; no other gesture settles it. The
        // release is swallowed only if its press was (ours); a press that went down on a container screen's slot is left
        // to the game, which finishes its own drag with the now empty cursor.
        if (action == GLFW.GLFW_RELEASE && TrashPanelInput.onRelease(button, mouseX, mouseY)) {
            return PRESSES.has(button);
        }

        if (action == GLFW.GLFW_RELEASE && PanelSelectionInput.onRelease(button, mouseX, mouseY)) {
            return true;
        }

        if (action == GLFW.GLFW_RELEASE && PanelDragInput.onRelease(button, mouseX, mouseY)) {
            return true;
        }

        if (action == GLFW.GLFW_RELEASE && state.isDragging()) {
            finishDrag(state);
            return true;
        }

        if (action == GLFW.GLFW_RELEASE && state.isResizing()) {
            finishResize(state);
            return true;
        }

        return false;
    }

    public static boolean onMouseDragged(double mouseX, double mouseY) {
        FloatingPanelState state = FloatingPanelState.get();
        if (!state.isVisible()) {
            return false;
        }
        if (state.isDragging()) {
            state.updateDrag((int) mouseX, (int) mouseY);
            return true;
        }
        if (state.isResizing()) {
            state.updateResize((int) mouseX, (int) mouseY);
            return true;
        }
        return false;
    }

    /**
     * 021/024: whether putting what the player holds into this tool-area slot would break the one-per-area limit; if so
     * the player is told in the chat. Reads the same stack the server will (the cursor, or with Alt and no container
     * screen the main-hand item).
     */
    private static boolean refusedByLimit(PanelArea area, int slotIndex) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean screenOpen = ContainerScreenCompat.isOpenContainerScreen(minecraft.screen);
        ItemStack held = !screenOpen && Screen.hasAltDown() && minecraft.player != null
                ? minecraft.player.getMainHandItem()
                : FloatingPanelRenderer.cursorStack(minecraft);
        if (held.isEmpty()) {
            return false;
        }
        // 048: a liquid tank that the backpack's tier does not take, or that the bottom area cannot have (one for each liquid, and it
        // must hold what is stored); the same rule the server applies, so a request that is sure to fail is not sent
        ClientBackpackView view = ClientBackpackView.get();
        TankPlacement.Verdict tankVerdict = TankItem.check(area, held, slotIndex, view.toolStacks(area), view.backpackTier(), view.fluids());
        if (tankVerdict != TankPlacement.Verdict.OK) {
            FloatingPanelEvents.chat(minecraft, TankItem.refusal(tankVerdict, held));
            return true;
        }
        // 052: a second light in the bottom area is refused (the server's rule, so a request that is sure to fail is not sent)
        if (pnnh.mcfloatingbackpack.light.ToolLightRules.check(
                        area,
                        held,
                        slotIndex,
                        view.toolStacks(area),
                        pnnh.mcfloatingbackpack.light.LightTags::isLight)
                != pnnh.mcfloatingbackpack.light.ToolLightRules.Verdict.OK) {
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.light.duplicate"));
            return true;
        }
        // 053: the right area takes one mobile jukebox (the server's rule, so a request that is sure to fail is not sent)
        if (pnnh.mcfloatingbackpack.inventory.ToolSingleRules.check(
                        PanelArea.RIGHT,
                        area,
                        held,
                        slotIndex,
                        view.toolStacks(area),
                        stack -> stack.is(ModItems.MOBILE_JUKEBOX.get()))
                != pnnh.mcfloatingbackpack.inventory.ToolSingleRules.Verdict.OK) {
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.limit.mobile_jukebox"));
            return true;
        }
        // 054: and one mobile crafting table
        if (pnnh.mcfloatingbackpack.inventory.ToolSingleRules.check(
                        PanelArea.RIGHT,
                        area,
                        held,
                        slotIndex,
                        view.toolStacks(area),
                        stack -> stack.is(ModItems.MOBILE_CRAFTING_TABLE.get()))
                != pnnh.mcfloatingbackpack.inventory.ToolSingleRules.Verdict.OK) {
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.limit.mobile_crafting_table"));
            return true;
        }
        // 055: and one mobile furnace
        if (pnnh.mcfloatingbackpack.inventory.ToolSingleRules.check(
                        PanelArea.RIGHT,
                        area,
                        held,
                        slotIndex,
                        view.toolStacks(area),
                        stack -> stack.is(ModItems.MOBILE_FURNACE.get()))
                != pnnh.mcfloatingbackpack.inventory.ToolSingleRules.Verdict.OK) {
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.limit.mobile_furnace"));
            return true;
        }
        // 068: the bottom area takes one quick access, and only the backpack's own tier
        pnnh.mcfloatingbackpack.inventory.quick.QuickAccessPlace.Verdict quick =
                pnnh.mcfloatingbackpack.item.QuickAccessItem.placement(
                        area == PanelArea.BOTTOM, view.backpackTier(), held, slotIndex, view.toolStacks(area));
        if (quick == pnnh.mcfloatingbackpack.inventory.quick.QuickAccessPlace.Verdict.WRONG_TIER) {
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.quick.wrong_tier"));
            return true;
        }
        if (quick == pnnh.mcfloatingbackpack.inventory.quick.QuickAccessPlace.Verdict.DUPLICATE) {
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.limit.quick_access"));
            return true;
        }
        // 069: the bottom area takes one oxygen tank
        if (pnnh.mcfloatingbackpack.inventory.ToolSingleRules.check(
                        PanelArea.BOTTOM,
                        area,
                        held,
                        slotIndex,
                        view.toolStacks(area),
                        stack -> stack.is(ModItems.OXYGEN_TANK.get()))
                != pnnh.mcfloatingbackpack.inventory.ToolSingleRules.Verdict.OK) {
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.limit.oxygen_tank"));
            return true;
        }
        // 052: a light in the bottom area only shines through LambDynamicLights, which the player installs themselves: say so once.
        if (area == PanelArea.BOTTOM
                && pnnh.mcfloatingbackpack.light.LightTags.isLight(held)
                && !lightNeedsModHinted
                && !net.neoforged.fml.ModList.get().isLoaded("lambdynlights")) {
            lightNeedsModHinted = true;
            FloatingPanelEvents.chat(minecraft, Component.translatable("message.mcfloatingbackpack.light.needs_mod"));
        }
        if (ToolAreaRules.canPlace(
                        area,
                        held,
                        slotIndex,
                        ClientBackpackView.get().toolStacks(area),
                        stack -> stack.is(ModItems.TRASH_CAN.get()),
                        stack -> stack.is(ModItems.TAG_MANAGER.get()),
                        stack -> stack.is(ModItems.AUTO_PICKUP.get()))) {
            return false;
        }
        String key = held.is(ModItems.TRASH_CAN.get())
                ? "message.mcfloatingbackpack.limit.trash_can"
                : held.is(ModItems.AUTO_PICKUP.get())
                        ? "message.mcfloatingbackpack.limit.auto_pickup"
                        : "message.mcfloatingbackpack.limit.tag_manager";
        FloatingPanelEvents.chat(minecraft, Component.translatable(key));
        return true;
    }

    /** 052: the hint that a light needs LambDynamicLights was shown in this game session. */
    private static boolean lightNeedsModHinted;

    /** 065: a mobile jukebox, crafting table or furnace. */
    public static boolean isMobileTool(net.minecraft.world.item.ItemStack stack) {
        return stack.is(ModItems.MOBILE_JUKEBOX.get())
                || stack.is(ModItems.MOBILE_CRAFTING_TABLE.get())
                || stack.is(ModItems.MOBILE_FURNACE.get());
    }

    static void sendClick(int slotIndex, boolean rightClick) {
        sendClick(PanelArea.MAIN, slotIndex, rightClick);
    }

    /**
     * 037: whether what the player holds cannot go into this cell of the main area because it is in a category extension row that
     * takes something else. Reads the same stack the server will (the cursor, or with Alt and no container screen the main-hand
     * item). Taking out is never refused. Only the server decides; this spares a request that is certain to change nothing, and the
     * guess is generous when it cannot be sure (see {@link ClientPlacement}).
     */
    private static boolean refusedByRow(int slotIndex) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean screenOpen = ContainerScreenCompat.isOpenContainerScreen(minecraft.screen);
        ItemStack held = !screenOpen && Screen.hasAltDown() && minecraft.player != null
                ? minecraft.player.getMainHandItem()
                : FloatingPanelRenderer.cursorStack(minecraft);
        return !held.isEmpty() && !ClientPlacement.canPlace(ClientBackpackView.get(), slotIndex, held);
    }

    static void sendClick(PanelArea area, int slotIndex, boolean rightClick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        if (area == PanelArea.MAIN && refusedByRow(slotIndex)) {
            return;
        }
        BackpackRef ref = ClientBackpackView.get().getActiveRef();
        if (ref == null) {
            ref = BackpackRef.resolve(minecraft.player);
        }
        if (ref == null) {
            stateClose();
            return;
        }
        // 014: Alt (Option on macOS) swaps with the main-hand item; Shift is the selection key.
        boolean swapHand = Screen.hasAltDown();
        boolean screenOpen = ContainerScreenCompat.isOpenContainerScreen(minecraft.screen);
        // 027: the server must know the creative cursor before it handles this click.
        CreativeCursorClient.flush();
        PacketDistributor.sendToServer(
                new BackpackClickPayload(
                        area.toByte(),
                        slotIndex,
                        swapHand,
                        rightClick,
                        screenOpen,
                        true,
                        ref.source().ordinal(),
                        ref.invIndex(),
                        // 066: 0 on a single backpack's tab; on the "all" tab the epoch the flat cell numbers were made with
                        pnnh.mcfloatingbackpack.client.panel.combined.ClientCombinedState.get().requestEpoch()));
    }

    private static void stateClose() {
        FloatingPanelState.get().setVisible(false);
        ClientBackpackView.get().clear();
    }

    private static void finishDrag(FloatingPanelState state) {
        Minecraft minecraft = Minecraft.getInstance();
        state.endDrag();
        state.clampToScreen(
                minecraft.getWindow().getGuiScaledWidth(),
                minecraft.getWindow().getGuiScaledHeight());
        FloatingPanelConfig.saveFrom(state);
    }

    private static void finishResize(FloatingPanelState state) {
        state.endResize();
        FloatingPanelConfig.saveFrom(state);
    }

    /**
     * 047: asks the server to tidy the backpack: merge the stacks, put them in order, the category rows first. Nothing is sent while
     * something is held on the cursor (the server refuses then too); the selection is cleared because the cells change under it.
     * No prediction: what the panel shows next is the server's answer.
     */
    private static void sortBackpack() {
        // 066: on the "all" tab the button only changes how the grid is shown: nothing is held back, nothing is sent
        if (pnnh.mcfloatingbackpack.client.panel.combined.ClientCombinedState.get().isAllSelected()) {
            PanelSelection.get().clear();
            pnnh.mcfloatingbackpack.client.panel.combined.ClientCombinedView.get().sortNow();
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!FloatingPanelRenderer.cursorStack(minecraft).isEmpty()) {
            return;
        }
        PanelSelection.get().clear();
        PacketDistributor.sendToServer(new BackpackSortPayload());
    }
}
