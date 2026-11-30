package pnnh.mcfloatingbackpack.compat.accessories;

import io.wispforest.accessories.api.AccessoriesAPI;

import net.minecraft.world.item.Item;

import pnnh.mcfloatingbackpack.inventory.BackpackRef;
import pnnh.mcfloatingbackpack.inventory.worn.WornBackpacks;
import pnnh.mcfloatingbackpack.item.ModItems;

/**
 * 034: the one entry into the Accessories support that both sides run. The mod's constructor calls {@link #register()} only when
 * Accessories is loaded, and its signature has no Accessories type, so the main class never causes an Accessories class to load. The
 * client also registers its renderers ({@link AccessoriesClientCompat}).
 */
public final class AccessoriesCompat {
    private AccessoriesCompat() {
    }

    /** Adds the Accessories back slot to the places a backpack is worn (see {@code WornBackpacks}); both sides run it. */
    public static void register() {
        WornBackpacks.register(new AccessoriesWornSource("back", BackpackRef.Source.ACCESSORIES, 20));
        // 061: the dedicated slot and the charm slot, after it (see CuriosCompat.register)
        WornBackpacks.register(new AccessoriesWornSource("floating_backpack", BackpackRef.Source.ACCESSORIES_DEDICATED, 21));
        WornBackpacks.register(new AccessoriesWornSource("charm", BackpackRef.Source.ACCESSORIES_CHARM, 22));
    }

    /**
     * 036 / 070: tells Accessories that floating and combined backpacks are not equipped by a right click, and that combined packs stay
     * one per slot type ({@link CombinedAccessory}). Floating packs may share a type ({@link BackpackAccessory}). Both sides run it from
     * common setup once the items exist.
     */
    public static void registerAccessories() {
        for (Item item : new Item[] {
            ModItems.LEATHER_FLOATING_BACKPACK.get(),
            ModItems.IRON_FLOATING_BACKPACK.get(),
            ModItems.GOLD_FLOATING_BACKPACK.get(),
            ModItems.DIAMOND_FLOATING_BACKPACK.get(),
            ModItems.NETHERITE_FLOATING_BACKPACK.get()
        }) {
            AccessoriesAPI.registerAccessory(item, new BackpackAccessory());
        }
        for (var holder : ModItems.COMBINED_BACKPACKS.values()) {
            AccessoriesAPI.registerAccessory(holder.get(), new CombinedAccessory());
        }
    }
}
