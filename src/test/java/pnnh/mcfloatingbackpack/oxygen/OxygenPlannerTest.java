package pnnh.mcfloatingbackpack.oxygen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Action;
import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Notice;
import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Plan;
import pnnh.mcfloatingbackpack.oxygen.OxygenPlanner.Situation;

class OxygenPlannerTest {
    private static Situation base(boolean underWater, boolean needsAir, int amount) {
        return new Situation(true, false, true, amount, 8, underWater, needsAir);
    }

    @Test
    void noBackpack() {
        Plan plan = OxygenPlanner.decide(new Situation(false, false, false, 0, 8, false, true));
        assertEquals(Action.NONE, plan.action());
        assertEquals(Notice.NO_BACKPACK, plan.notice());
    }

    @Test
    void protectedBackpack() {
        Plan plan = OxygenPlanner.decide(new Situation(false, true, false, 0, 8, false, true));
        assertEquals(Notice.BACKPACK_PROTECTED, plan.notice());
    }

    @Test
    void noTank() {
        Plan plan = OxygenPlanner.decide(new Situation(true, false, false, 3, 8, false, true));
        assertEquals(Notice.NO_TANK, plan.notice());
        assertEquals(3, plan.nextAmount());
    }

    @Test
    void fillOnLand() {
        Plan plan = OxygenPlanner.decide(base(false, true, 2));
        assertEquals(Action.FILL, plan.action());
        assertEquals(3, plan.nextAmount());
        assertNull(plan.notice());
    }

    @Test
    void fullOnLand() {
        assertEquals(Notice.FULL, OxygenPlanner.decide(base(false, true, 8)).notice());
    }

    @Test
    void useUnderwaterWhenNeedsAir() {
        Plan plan = OxygenPlanner.decide(base(true, true, 4));
        assertEquals(Action.USE, plan.action());
        assertEquals(3, plan.nextAmount());
    }

    @Test
    void airFullUnderwaterDoesNotUse() {
        assertEquals(Notice.AIR_FULL, OxygenPlanner.decide(base(true, false, 4)).notice());
    }

    @Test
    void emptyUnderwater() {
        assertEquals(Notice.EMPTY, OxygenPlanner.decide(base(true, true, 0)).notice());
    }
}
