package pnnh.mcfloatingbackpack.inventory.revision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DataRevisionTest {
    @Test
    void theCurrentRevisionIsNineSince069AddedOxygen() {
        assertEquals(9, DataRevision.CURRENT);
    }

    @Test
    void onlyAHigherRevisionIsNewer() {
        assertFalse(DataRevision.isNewer(0));
        assertFalse(DataRevision.isNewer(1));
        assertFalse(DataRevision.isNewer(2));
        assertFalse(DataRevision.isNewer(3));
        assertFalse(DataRevision.isNewer(4));
        assertFalse(DataRevision.isNewer(5));
        assertFalse(DataRevision.isNewer(6));
        assertFalse(DataRevision.isNewer(7));
        assertFalse(DataRevision.isNewer(8));
        assertFalse(DataRevision.isNewer(9));
        assertTrue(DataRevision.isNewer(10));
        assertTrue(DataRevision.isNewer(99));
    }

    @Test
    void aMissingOrNegativeStampReadsAsZero() {
        assertEquals(0, DataRevision.readStored(null));
        assertEquals(0, DataRevision.readStored(-5));
        assertEquals(0, DataRevision.readStored(0));
        assertEquals(7, DataRevision.readStored(7));
        assertFalse(DataRevision.isNewer(DataRevision.readStored(null)));
        assertFalse(DataRevision.isNewer(DataRevision.readStored(-1)));
    }
}
