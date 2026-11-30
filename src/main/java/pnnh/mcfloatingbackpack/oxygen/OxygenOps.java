package pnnh.mcfloatingbackpack.oxygen;

/**
 * 069: one fill or use of an air charge. Pure logic.
 */
public final class OxygenOps {
    public record Fill(int next, int added) {
    }

    public record Use(int next, int used) {
    }

    private OxygenOps() {
    }

    /** Adds at most one charge, never past {@code capacity}. */
    public static Fill fill(int amount, int capacity) {
        int safe = Math.max(0, amount);
        int cap = Math.max(0, capacity);
        if (safe >= cap) {
            return new Fill(cap, 0);
        }
        return new Fill(safe + 1, 1);
    }

    /** Removes one charge when any remain. */
    public static Use use(int amount) {
        int safe = Math.max(0, amount);
        if (safe < 1) {
            return new Use(safe, 0);
        }
        return new Use(safe - 1, 1);
    }
}
