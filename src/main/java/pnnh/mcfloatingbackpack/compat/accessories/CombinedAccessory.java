package pnnh.mcfloatingbackpack.compat.accessories;

import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotReference;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import pnnh.mcfloatingbackpack.compat.CompatConfig;
import pnnh.mcfloatingbackpack.compat.ServerCompatLevels;
import pnnh.mcfloatingbackpack.inventory.worn.SlotLimit;
import pnnh.mcfloatingbackpack.item.CombinedBackpackItem;

/**
 * 070: what Accessories is told about a combined backpack: it may go into a slot type only if no other combined backpack (of any tier) is
 * in a real slot of that type ({@link SlotLimit}). Floating backpacks are not counted. Accessories asks when a stack is put in; it does not
 * ask again later. The limit holds only while this mod's compatibility with Accessories is at FULL. Whatever goes wrong reads as "allowed".
 *
 * <p>A combined backpack is also <em>not</em> equipped by a right click ({@code canEquipFromUse} is false), as for floating backpacks
 * (036).
 */
final class CombinedAccessory implements Accessory {
    @Override
    public boolean canEquipFromUse(ItemStack stack, SlotReference reference) {
        return false;
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotReference reference) {
        try {
            if (reference.entity() == null) {
                return true;
            }
            boolean enforced = reference.entity().level().isClientSide()
                    ? CompatConfig.policy().specificAdaptation("accessories")
                    : ServerCompatLevels.specificAdaptation("accessories");
            if (!enforced) {
                return true;
            }
            Container accessories = reference.slotContainer().getAccessories();
            int others = 0;
            for (int slot = 0; slot < accessories.getContainerSize(); slot++) {
                if (slot != reference.slot() && CombinedBackpackItem.isCombined(accessories.getItem(slot))) {
                    others++;
                }
            }
            return SlotLimit.allows(others, true);
        } catch (RuntimeException e) {
            return true;
        }
    }
}
