package pnnh.mcfloatingbackpack.oxygen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import pnnh.mcfloatingbackpack.item.BackpackTier;

class OxygenCapacityTest {
    @Test
    void fiveTiersMatchTheSpec() {
        assertEquals(8, OxygenCapacity.forTier(BackpackTier.LEATHER));
        assertEquals(16, OxygenCapacity.forTier(BackpackTier.IRON));
        assertEquals(32, OxygenCapacity.forTier(BackpackTier.GOLD));
        assertEquals(64, OxygenCapacity.forTier(BackpackTier.DIAMOND));
        assertEquals(128, OxygenCapacity.forTier(BackpackTier.NETHERITE));
    }

    @Test
    void unknownTierUsesLeather() {
        assertEquals(8, OxygenCapacity.forTier(null));
    }
}
