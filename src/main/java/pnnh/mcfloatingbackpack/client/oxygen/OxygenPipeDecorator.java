package pnnh.mcfloatingbackpack.client.oxygen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.IItemDecorator;

import pnnh.mcfloatingbackpack.inventory.BackpackContents;
import pnnh.mcfloatingbackpack.inventory.BackpackRef;
import pnnh.mcfloatingbackpack.inventory.ModDataComponents;
import pnnh.mcfloatingbackpack.inventory.PanelArea;
import pnnh.mcfloatingbackpack.item.BackpackTier;
import pnnh.mcfloatingbackpack.item.FloatingBackpackItem;
import pnnh.mcfloatingbackpack.item.ModItems;
import pnnh.mcfloatingbackpack.oxygen.OxygenBar;
import pnnh.mcfloatingbackpack.oxygen.OxygenCapacity;

/**
 * 069: level bar on the oxygen pipe in the inventory / hotbar. Reads the B-key backpack's component; does not need the panel open.
 */
@OnlyIn(Dist.CLIENT)
public final class OxygenPipeDecorator implements IItemDecorator {
    public static final OxygenPipeDecorator INSTANCE = new OxygenPipeDecorator();

    private OxygenPipeDecorator() {
    }

    @Override
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        Player player = Minecraft.getInstance().player;
        OxygenBar.State state = OxygenBar.State.DISABLED;
        int amount = 0;
        int capacity = 1;
        if (player != null) {
            BackpackRef ref = BackpackRef.resolve(player);
            if (ref != null) {
                ItemStack backpack = ref.getStack(player);
                if (!backpack.isEmpty()) {
                    BackpackContents contents = backpack.getOrDefault(
                            ModDataComponents.BACKPACK_CONTENTS.get(), BackpackContents.empty(BackpackTier.LEATHER.capacity()));
                    boolean hasTank = false;
                    for (ItemStack tool : contents.tools().list(PanelArea.BOTTOM)) {
                        if (tool.is(ModItems.OXYGEN_TANK.get())) {
                            hasTank = true;
                            break;
                        }
                    }
                    if (hasTank) {
                        state = OxygenBar.State.ENABLED;
                        amount = contents.oxygen();
                        BackpackTier tier = FloatingBackpackItem.tierOf(backpack);
                        capacity = OxygenCapacity.forTier(tier);
                    }
                }
            }
        }
        int x = xOffset + OxygenBar.OFFSET;
        int y = yOffset + OxygenBar.OFFSET;
        int border = state == OxygenBar.State.DISABLED ? OxygenBar.COLOR_DISABLED : OxygenBar.COLOR_BACKING;
        graphics.fill(x, y, x + OxygenBar.WIDTH, y + OxygenBar.HEIGHT, border);
        if (state == OxygenBar.State.ENABLED) {
            int fill = OxygenBar.fillPixels(amount, capacity, OxygenBar.HEIGHT);
            if (fill > 0) {
                int top = y + OxygenBar.HEIGHT - fill;
                graphics.fill(x, top, x + OxygenBar.WIDTH, y + OxygenBar.HEIGHT, OxygenBar.COLOR_FILL);
            }
        }
        return false;
    }
}
