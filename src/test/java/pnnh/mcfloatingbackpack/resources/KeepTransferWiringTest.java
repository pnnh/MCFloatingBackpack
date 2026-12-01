package pnnh.mcfloatingbackpack.resources;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import pnnh.mcfloatingbackpack.inventory.tags.KeepTransfer;
import pnnh.mcfloatingbackpack.inventory.tags.PresetTags;

/** 071: keep is a preset and Ctrl quick-transfer out skips it on both sides. */
class KeepTransferWiringTest {
    private static final Path SRC = Path.of("src/main/java/pnnh/mcfloatingbackpack");
    private static final Path LANG = Path.of("src/main/resources/assets/mcfloatingbackpack/lang");

    private static String read(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    @Test
    void keepIsAPresetWithLanguageKeys() throws IOException {
        assertTrue(PresetTags.isPreset(KeepTransfer.TAG));
        assertTrue(PresetTags.ids().contains("keep"));
        assertTrue(read(LANG.resolve("en_us.json")).contains("\"tag.mcfloatingbackpack.preset.keep\""));
        assertTrue(read(LANG.resolve("zh_cn.json")).contains("\"tag.mcfloatingbackpack.preset.keep\""));
    }

    @Test
    void serverAndClientSkipKeepOnQuickOut() throws IOException {
        String payload = read(SRC.resolve("network/BackpackQuickTransferPayload.java"));
        assertTrue(payload.contains("KeepTransfer"));
        assertTrue(payload.contains("keepBlocks"));
        assertTrue(payload.contains("skipKeep"));
        String input = read(SRC.resolve("client/panel/QuickTransferInput.java"));
        assertTrue(input.contains("panelHasTransferable"));
        assertTrue(input.contains("KeepTransfer"));
        String all = read(SRC.resolve("inventory/combined/AllContext.java"));
        assertTrue(all.contains("keepBlocksQuickOut"));
        assertTrue(payload.contains("inventoryToBackpack"), "inbound helper remains");
        // keep gate is only wired on the out path helpers, not on inventoryToBackpack's body
        int invToBp = payload.indexOf("static pnnh.mcfloatingbackpack.inventory.nesting.NestingRules.Verdict inventoryToBackpack");
        assertTrue(invToBp > 0);
        String inbound = payload.substring(invToBp, payload.indexOf("static void backpackOut", invToBp));
        assertFalse(inbound.contains("KeepTransfer") || inbound.contains("keepBlocks"), "TO_BACKPACK must not skip keep");
        assertTrue(read(SRC.resolve("network/BackpackNetwork.java")).contains("versioned(\"26\")"));
    }
}
