package pnnh.mcfloatingbackpack.oxygen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OxygenBarTest {
    @Test
    void emptyIsZeroPixels() {
        assertEquals(0, OxygenBar.fillPixels(0, 8, OxygenBar.HEIGHT));
        assertEquals(0, OxygenBar.fillPixels(1, 0, OxygenBar.HEIGHT));
    }

    @Test
    void halfIsAboutSeven() {
        assertEquals(7, OxygenBar.fillPixels(4, 8, OxygenBar.HEIGHT));
    }

    @Test
    void fullIsHeight() {
        assertEquals(OxygenBar.HEIGHT, OxygenBar.fillPixels(8, 8, OxygenBar.HEIGHT));
    }

    @Test
    void anyPositiveIsAtLeastOne() {
        assertEquals(1, OxygenBar.fillPixels(1, 128, OxygenBar.HEIGHT));
    }

    @Test
    void barFitsInsideTheItemSquareWithOnePixelInset() {
        assertEquals(14, OxygenBar.HEIGHT);
        assertEquals(1, OxygenBar.OFFSET);
        assertEquals(16, OxygenBar.OFFSET + OxygenBar.HEIGHT + OxygenBar.OFFSET);
    }
}
