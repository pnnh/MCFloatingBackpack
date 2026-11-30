package pnnh.mcfloatingbackpack.compat.curios;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import pnnh.mcfloatingbackpack.compat.CompatConfig;
import pnnh.mcfloatingbackpack.compat.ServerCompatLevels;
import pnnh.mcfloatingbackpack.inventory.worn.SlotLimit;
import pnnh.mcfloatingbackpack.item.CombinedBackpackItem;

/**
 * 070: what Curios is told about a combined backpack: it may go into a slot type only if no other combined backpack (of any tier) is in a
 * real slot of that type ({@link SlotLimit}). Floating backpacks are not counted. Curios asks when a stack is put into a slot; it does not
 * ask again later, so a second combined backpack that got in another way (a command, creative mode) is left where it is. The limit only
 * holds while this mod's compatibility with Curios is at FULL. Whatever goes wrong reads as "allowed".
 *
 * <p>{@code canEquipFromUse} is not overridden (default false), so a right click does not equip a combined backpack.
 */
final class CombinedCurioItem implements ICurioItem {
    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        try {
            LivingEntity entity = context.entity();
            if (entity == null || context.cosmetic()) {
                return true;
            }
            boolean enforced = entity.level().isClientSide()
                    ? CompatConfig.policy().specificAdaptation("curios")
                    : ServerCompatLevels.specificAdaptation("curios");
            if (!enforced) {
                return true;
            }
            ICurioStacksHandler handler = CuriosApi.getCuriosInventory(entity)
                    .flatMap(inventory -> inventory.getStacksHandler(context.identifier()))
                    .orElse(null);
            if (handler == null) {
                return true;
            }
            IDynamicStackHandler stacks = handler.getStacks();
            int others = 0;
            for (int slot = 0; slot < stacks.getSlots(); slot++) {
                if (slot != context.index() && CombinedBackpackItem.isCombined(stacks.getStackInSlot(slot))) {
                    others++;
                }
            }
            return SlotLimit.allows(others, true);
        } catch (RuntimeException e) {
            return true;
        }
    }
}
