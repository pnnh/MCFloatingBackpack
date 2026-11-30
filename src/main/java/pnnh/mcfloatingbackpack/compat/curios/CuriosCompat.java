package pnnh.mcfloatingbackpack.compat.curios;

import pnnh.mcfloatingbackpack.inventory.BackpackRef;
import pnnh.mcfloatingbackpack.inventory.worn.WornBackpacks;

/**
 * 033: the one entry into the Curios support. The mod's constructor calls {@link #register()} only when Curios is loaded, and its
 * signature has no Curios type, so the main class never causes a Curios class to load; when Curios is not there, nothing here runs.
 */
public final class CuriosCompat {
    private CuriosCompat() {
    }

    /** Adds the Curios back slot to the places a backpack is worn (see {@code WornBackpacks}); both sides run it. */
    public static void register() {
        WornBackpacks.register(new CuriosWornSource("back", BackpackRef.Source.CURIOS, 10));
        // 061: the dedicated slot and the charm slot, after it; every one of them is registered whether or not the dedicated slot's start-up
        // switch is on (without the slot the source has no slots to look at)
        WornBackpacks.register(new CuriosWornSource("floating_backpack", BackpackRef.Source.CURIOS_DEDICATED, 11));
        WornBackpacks.register(new CuriosWornSource("charm", BackpackRef.Source.CURIOS_CHARM, 12));
    }

    /**
     * 061 / 070: registers Curios behaviour for floating and combined backpacks once the items exist. Floating packs may share a slot type
     * ({@link BackpackCurioItem}); combined packs stay one per type ({@link CombinedCurioItem}). Both sides run it from common setup.
     */
    public static void registerCurios() {
        for (net.minecraft.world.item.Item item : new net.minecraft.world.item.Item[] {
            pnnh.mcfloatingbackpack.item.ModItems.LEATHER_FLOATING_BACKPACK.get(),
            pnnh.mcfloatingbackpack.item.ModItems.IRON_FLOATING_BACKPACK.get(),
            pnnh.mcfloatingbackpack.item.ModItems.GOLD_FLOATING_BACKPACK.get(),
            pnnh.mcfloatingbackpack.item.ModItems.DIAMOND_FLOATING_BACKPACK.get(),
            pnnh.mcfloatingbackpack.item.ModItems.NETHERITE_FLOATING_BACKPACK.get()
        }) {
            top.theillusivec4.curios.api.CuriosApi.registerCurio(item, new BackpackCurioItem());
        }
        for (var holder : pnnh.mcfloatingbackpack.item.ModItems.COMBINED_BACKPACKS.values()) {
            top.theillusivec4.curios.api.CuriosApi.registerCurio(holder.get(), new CombinedCurioItem());
        }
    }
}
