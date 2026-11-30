package pnnh.mcfloatingbackpack.oxygen;

import java.util.Optional;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResultHolder;

import pnnh.mcfloatingbackpack.inventory.BackpackInventory;
import pnnh.mcfloatingbackpack.inventory.BackpackRef;
import pnnh.mcfloatingbackpack.inventory.identity.BackpackGate;
import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Action;
import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Plan;
import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Situation;

/**
 * 069: server-side fill / use for the oxygen pipe. Finds the B-key backpack, asks {@link OxygenPlanner}, then commits oxygen
 * and (on use) refills the player's air.
 */
public final class OxygenActions {
    public enum Result {
        REFUSED,
        DONE
    }

    private OxygenActions() {
    }

    private record Found(BackpackRef ref, BackpackInventory inventory, boolean protectedOne) {
        boolean usable() {
            return inventory != null;
        }
    }

    private static Found find(ServerPlayer player) {
        BackpackRef ref = BackpackRef.resolve(player);
        if (ref == null || !ref.stillValid(player)) {
            return new Found(null, null, false);
        }
        Optional<BackpackInventory> acquired = BackpackGate.acquire(player, ref);
        if (acquired.isEmpty()) {
            return new Found(ref, null, true);
        }
        return new Found(ref, acquired.get(), false);
    }

    /** Whether the player still needs air the way vanilla drowning does. */
    static boolean needsAir(ServerPlayer player) {
        if (player.getAirSupply() >= player.getMaxAirSupply()) {
            return false;
        }
        if (player.canBreatheUnderwater()) {
            return false;
        }
        if (player.hasEffect(MobEffects.WATER_BREATHING) || player.hasEffect(MobEffects.CONDUIT_POWER)) {
            return false;
        }
        return true;
    }

    private static Situation situation(ServerPlayer player, Found found) {
        if (!found.usable()) {
            return new Situation(false, found.protectedOne(), false, 0, 0, player.isUnderWater(), needsAir(player));
        }
        BackpackInventory inventory = found.inventory();
        return new Situation(
                true,
                false,
                inventory.hasOxygenTank(),
                inventory.oxygen(),
                OxygenCapacity.forTier(inventory.tier()),
                player.isUnderWater(),
                needsAir(player));
    }

    /**
     * Right-click with the oxygen pipe: fill when not underwater, use (refill air) when underwater.
     */
    public static Result useOrFill(ServerPlayer player) {
        Found found = find(player);
        Plan plan = OxygenPlanner.decide(situation(player, found));
        if (plan.action() == Action.NONE) {
            OxygenNotices.send(player, plan.notice());
            return Result.REFUSED;
        }
        found.inventory().setOxygen(plan.nextAmount());
        found.ref().saveInventory(player, found.inventory());
        if (plan.action() == Action.USE) {
            player.setAirSupply(player.getMaxAirSupply());
        }
        return Result.DONE;
    }

    /** Convenience for the item: same as {@link #useOrFill}, returning a holder for the stack. */
    public static InteractionResultHolder<ItemStack> holdResult(ServerPlayer player, ItemStack stack) {
        return useOrFill(player) == Result.DONE
                ? InteractionResultHolder.success(stack)
                : InteractionResultHolder.fail(stack);
    }
}
