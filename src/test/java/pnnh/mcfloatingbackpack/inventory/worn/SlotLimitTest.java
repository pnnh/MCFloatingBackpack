package pnnh.mcfloatingbackpack.inventory.worn;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 061 / 070: SlotLimit algorithm (070 callers: combined backpack canEquip — at most one combined per slot type). Floating backpacks no
 * longer call this.
 */
class SlotLimitTest {
    @Test
    void anEmptyTypeTakesOne() {
        assertTrue(SlotLimit.allows(0, true));
    }

    @Test
    void aTypeWithABackpackAlreadyRefusesAnother() {
        assertFalse(SlotLimit.allows(1, true));
        assertFalse(SlotLimit.allows(2, true), "a type that got two by commands still refuses a third");
    }

    @Test
    void nothingIsLimitedWhenTheModIsNotAtFull() {
        assertTrue(SlotLimit.allows(0, false));
        assertTrue(SlotLimit.allows(1, false));
        assertTrue(SlotLimit.allows(5, false));
    }

    @Test
    void aNegativeCountIsTreatedAsNone() {
        assertTrue(SlotLimit.allows(-1, true));
    }
}
