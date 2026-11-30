package pnnh.mcfloatingbackpack.oxygen;

import pnnh.mcfloatingbackpack.item.BackpackTier;

/**
 * 069: how many air charges a backpack of a given tier can hold. Pure logic, no Minecraft types beyond the tier enum.
 */
public final class OxygenCapacity {
    private OxygenCapacity() {
    }

    /** Capacity for {@code tier}; when the tier is unknown, leather (the smallest). */
    public static int forTier(BackpackTier tier) {
        if (tier == null) {
            return 8;
        }
        return switch (tier) {
            case LEATHER -> 8;
            case IRON -> 16;
            case GOLD -> 32;
            case DIAMOND -> 64;
            case NETHERITE -> 128;
        };
    }
}
