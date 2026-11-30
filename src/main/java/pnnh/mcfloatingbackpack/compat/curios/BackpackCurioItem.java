package pnnh.mcfloatingbackpack.compat.curios;

import net.minecraft.world.item.ItemStack;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 061 / 070: what Curios is told about a floating backpack. 070: the same slot type may hold more than one floating backpack (of any
 * tier); {@link #canEquip} always allows. Combined backpacks keep a one-per-type limit in {@link CombinedCurioItem}.
 *
 * <p>Nothing else differs from Curios' default for an item: {@code canEquipFromUse} is not overridden, which makes it false, so a right
 * click does not equip a backpack (as before).
 */
final class BackpackCurioItem implements ICurioItem {
    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return true;
    }
}
