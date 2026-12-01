package pnnh.mcfloatingbackpack.inventory.tags;

import java.util.List;

/**
 * 071: whether an item type's tags block Ctrl quick-transfer <em>out</em> of the panel (to the inventory or an open
 * container). Inbound Ctrl transfer is not affected. Pure logic.
 */
public final class KeepTransfer {
    /** The built-in tag id; same string as in {@link PresetTags}. */
    public static final String TAG = "keep";

    private KeepTransfer() {
    }

    /** @param tagsOfItem the backpack's tags for one item registry id (may be null or empty) */
    public static boolean blocksQuickOut(List<String> tagsOfItem) {
        return tagsOfItem != null && tagsOfItem.contains(TAG);
    }
}
