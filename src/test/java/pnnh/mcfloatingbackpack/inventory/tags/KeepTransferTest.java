package pnnh.mcfloatingbackpack.inventory.tags;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** 071: keep blocks Ctrl quick-transfer out. */
class KeepTransferTest {
    @Test
    void keepBlocks() {
        assertTrue(KeepTransfer.blocksQuickOut(List.of("keep")));
        assertTrue(KeepTransfer.blocksQuickOut(List.of("trash", "keep", "quick")));
    }

    @Test
    void otherTagsOrEmptyDoNot() {
        assertFalse(KeepTransfer.blocksQuickOut(null));
        assertFalse(KeepTransfer.blocksQuickOut(List.of()));
        assertFalse(KeepTransfer.blocksQuickOut(List.of("quick", "trash")));
    }
}
