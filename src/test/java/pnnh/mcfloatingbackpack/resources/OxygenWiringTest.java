package pnnh.mcfloatingbackpack.resources;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/** 069: source-text checks for oxygen tank/pipe wiring. */
class OxygenWiringTest {
    private static final Path SRC = Path.of("src/main/java/pnnh/mcfloatingbackpack");

    private static String read(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    @Test
    void protocolIsTwentySixRevisionNineNoNewPayload() throws IOException {
        String network = read(SRC.resolve("network/BackpackNetwork.java"));
        assertTrue(network.contains("event.registrar(MCFloatingBackpack.MOD_ID).versioned(\"26\")"));
        assertTrue(network.contains("event.registrar(MCFloatingBackpack.MOD_ID).versioned(\"1\").optional()"));
        assertFalse(network.contains("OxygenPayload"));
        assertFalse(network.contains("BackpackOxygen"));
        String revision = read(SRC.resolve("inventory/revision/DataRevision.java"));
        assertTrue(revision.contains("CURRENT = 9;"));
        assertTrue(revision.contains("9 added the oxygen"));
    }

    @Test
    void contentsCodecCarriesOxygenOnDiskAndWire() throws IOException {
        String contents = read(SRC.resolve("inventory/BackpackContents.java"));
        assertTrue(contents.contains(".optionalFieldOf(\"oxygen\", 0)"));
        assertTrue(contents.contains("ByteBufCodecs.VAR_INT.encode(buf, contents.oxygen())"));
        assertTrue(contents.contains("int oxygen = ByteBufCodecs.VAR_INT.decode(buf)"));
        assertTrue(contents.contains("normalize(items, cursor, tools, tags, trash, pickupBlacklist, rows, fluids, oxygen, dataRevision)"));
        assertTrue(contents.contains("fit(items, cursor, tools, tags, trash, pickupBlacklist, rows, fluids, oxygen, capacity)"));
        String recipe = read(SRC.resolve("inventory/recipe/BackpackUpgradeRecipe.java"));
        assertTrue(recipe.contains("current.oxygen()"));
    }

    @Test
    void pipeUsesActionsAndActionsUseGate() throws IOException {
        String pipe = read(SRC.resolve("item/OxygenPipeItem.java"));
        assertTrue(pipe.contains("OxygenActions.holdResult"));
        String actions = read(SRC.resolve("oxygen/OxygenActions.java"));
        assertTrue(actions.contains("BackpackRef.resolve(player)"));
        assertTrue(actions.contains("BackpackGate.acquire(player, ref)"));
        assertTrue(actions.contains("setAirSupply"));
        assertTrue(actions.contains("hasOxygenTank()"));
        assertTrue(actions.contains("isUnderWater()"));
        assertTrue(actions.contains("OxygenCooldowns") || read(SRC.resolve("oxygen/OxygenNotices.java")).contains("OxygenCooldowns"));
    }

    @Test
    void placementUsesToolSingleRulesOnBottomInBothPlaces() throws IOException {
        String click = read(SRC.resolve("network/BackpackClickPayload.java"));
        assertTrue(click.contains("ModItems.OXYGEN_TANK.get()"));
        assertTrue(click.contains("PanelArea.BOTTOM"));
        assertTrue(click.contains("limit.oxygen_tank"));
        String input = read(SRC.resolve("client/panel/FloatingPanelInput.java"));
        assertTrue(input.contains("ModItems.OXYGEN_TANK.get()"));
        assertTrue(input.contains("limit.oxygen_tank"));
        assertTrue(read(SRC.resolve("inventory/BackpackInventory.java")).contains("hasOxygenTank()"));
        assertTrue(read(SRC.resolve("inventory/BackpackInventory.java")).contains("PanelArea.BOTTOM"));
    }

    @Test
    void decoratorIsRegisteredAndPanelDoesNotDrawOxygenTankBar() throws IOException {
        String setup = read(SRC.resolve("client/ClientSetup.java"));
        assertTrue(setup.contains("RegisterItemDecorationsEvent"));
        assertTrue(setup.contains("OxygenPipeDecorator.INSTANCE"));
        assertTrue(setup.contains("OXYGEN_PIPE"));
        String decorator = read(SRC.resolve("client/oxygen/OxygenPipeDecorator.java"));
        assertTrue(decorator.contains("IItemDecorator"));
        assertTrue(decorator.contains("BackpackRef.resolve"));
        String renderer = read(SRC.resolve("client/panel/FloatingPanelRenderer.java"));
        assertFalse(renderer.contains("OxygenBar"));
        assertFalse(renderer.contains("oxygen_tank") && renderer.contains("TankBar"));
    }

    @Test
    void logoutForgetsOxygenNoticeCooldown() throws IOException {
        String main = read(SRC.resolve("MCFloatingBackpack.java"));
        assertTrue(main.contains("OxygenCooldowns.forget(player.getUUID())"));
    }
}
