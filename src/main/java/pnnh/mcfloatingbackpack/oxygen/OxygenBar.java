package pnnh.mcfloatingbackpack.oxygen;

/**
 * 069: pixels for the level bar drawn on the oxygen pipe in the inventory. Inside the 16×16 item area with a 1-pixel inset
 * on every side (unlike the panel {@code TankBar}, which fills the cell's item square). Pure logic.
 */
public final class OxygenBar {
    public static final int WIDTH = 3;
    /** 14 = 16 item pixels minus 1 inset top and bottom, so the bar does not spill past the hotbar slot frame. */
    public static final int HEIGHT = 14;
    public static final int OFFSET = 1;
    public static final int COLOR_BACKING = 0xFF1A1A1A;
    /** Fill colour when the pipe is usable. */
    public static final int COLOR_FILL = 0xFF4FC3F7;
    /** Border / empty bar when the pipe is disabled (no backpack or no tank). */
    public static final int COLOR_DISABLED = 0xFF666666;

    public enum State {
        ENABLED,
        DISABLED
    }

    private OxygenBar() {
    }

    /** How many of {@code heightPx} pixels are filled. */
    public static int fillPixels(int amount, int capacity, int heightPx) {
        if (amount <= 0 || capacity <= 0 || heightPx <= 0) {
            return 0;
        }
        double ratio = Math.min(1.0, (double) amount / capacity);
        return Math.max(1, (int) Math.round(heightPx * ratio));
    }
}
