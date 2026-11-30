package pnnh.mcfloatingbackpack.inventory;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 069: oxygen is an optional disk field (default 0) and a trailing VAR_INT on the wire. Codecs need registries, so this is
 * source text only.
 */
class BackpackContentsOxygenCodecTest {
    private static final Path SRC = Path.of("src/main/java/pnnh/mcfloatingbackpack");

    private static String read(String relative) throws IOException {
        return Files.readString(SRC.resolve(relative), StandardCharsets.UTF_8);
    }

    @Test
    void diskFieldIsOptionalZeroDefault() throws IOException {
        String contents = read("inventory/BackpackContents.java");
        assertTrue(contents.contains(".optionalFieldOf(\"oxygen\", 0)"));
        assertTrue(contents.contains(".forGetter(BackpackContents::oxygen)"));
    }

    @Test
    void wireCodecAppendsOxygenAfterFluids() throws IOException {
        String contents = read("inventory/BackpackContents.java");
        int start = contents.indexOf("public static final StreamCodec<RegistryFriendlyByteBuf, BackpackContents> STREAM_CODEC");
        int end = contents.indexOf("public static BackpackContents empty(");
        String wire = contents.substring(start, end);
        int fluidsEncode = wire.indexOf("FluidStoreCodecs.STREAM_CODEC.encode");
        int oxygenEncode = wire.indexOf("ByteBufCodecs.VAR_INT.encode(buf, contents.oxygen())");
        assertTrue(fluidsEncode > 0 && oxygenEncode > fluidsEncode);
        int fluidsDecode = wire.indexOf("FluidStoreCodecs.STREAM_CODEC.decode");
        int oxygenDecode = wire.indexOf("int oxygen = ByteBufCodecs.VAR_INT.decode(buf)");
        assertTrue(fluidsDecode > 0 && oxygenDecode > fluidsDecode);
    }

    @Test
    void inventoryRoundTripsOxygen() throws IOException {
        String inventory = read("inventory/BackpackInventory.java");
        assertTrue(inventory.contains("inventory.setOxygen(fitted.oxygen())"));
        assertTrue(inventory.contains("reconciledRows(), fluids, oxygen, baseCapacity)"));
    }
}
