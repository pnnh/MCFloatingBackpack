package pnnh.mcfloatingbackpack.oxygen;

/**
 * 069: whether the oxygen pipe fills or uses air, and what to tell the player — decided before the backpack or air supply is
 * changed. Pure logic, no Minecraft types.
 */
public final class OxygenPlanner {
    public enum Notice {
        NO_BACKPACK,
        BACKPACK_PROTECTED,
        NO_TANK,
        FULL,
        EMPTY,
        AIR_FULL
    }

    public enum Action {
        FILL,
        USE,
        NONE
    }

    /**
     * @param backpackFound     the B-key backpack was found
     * @param backpackProtected found but protected (newer revision)
     * @param hasTank           bottom area has an oxygen tank
     * @param amount            current charges
     * @param capacity          max charges for the backpack tier
     * @param underWater        player is underwater
     * @param needsAir          player would drown / needs a refill
     */
    public record Situation(
            boolean backpackFound,
            boolean backpackProtected,
            boolean hasTank,
            int amount,
            int capacity,
            boolean underWater,
            boolean needsAir) {
    }

    public record Plan(Action action, int nextAmount, Notice notice) {
    }

    private OxygenPlanner() {
    }

    public static Plan decide(Situation situation) {
        if (!situation.backpackFound()) {
            return new Plan(
                    Action.NONE,
                    situation.amount(),
                    situation.backpackProtected() ? Notice.BACKPACK_PROTECTED : Notice.NO_BACKPACK);
        }
        if (!situation.hasTank()) {
            return new Plan(Action.NONE, situation.amount(), Notice.NO_TANK);
        }
        if (situation.underWater()) {
            if (!situation.needsAir()) {
                return new Plan(Action.NONE, situation.amount(), Notice.AIR_FULL);
            }
            OxygenOps.Use used = OxygenOps.use(situation.amount());
            if (used.used() == 0) {
                return new Plan(Action.NONE, situation.amount(), Notice.EMPTY);
            }
            return new Plan(Action.USE, used.next(), null);
        }
        OxygenOps.Fill filled = OxygenOps.fill(situation.amount(), situation.capacity());
        if (filled.added() == 0) {
            return new Plan(Action.NONE, situation.amount(), Notice.FULL);
        }
        return new Plan(Action.FILL, filled.next(), null);
    }
}
