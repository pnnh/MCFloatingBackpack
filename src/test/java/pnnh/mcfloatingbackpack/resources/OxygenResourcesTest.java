package pnnh.mcfloatingbackpack.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/** 069: oxygen tank and pipe assets, recipes, language keys. */
class OxygenResourcesTest {
    private static final Path RES = Path.of("src/main/resources");
    private static final Path ASSETS = RES.resolve("assets/mcfloatingbackpack");
    private static final Path DATA = RES.resolve("data/mcfloatingbackpack");

    private static String read(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    private static String pattern(String recipe) {
        Matcher matcher = Pattern.compile("\"pattern\":\\s*\\[([^\\]]*)\\]").matcher(recipe);
        assertTrue(matcher.find(), recipe);
        Matcher row = Pattern.compile("\"([^\"]*)\"").matcher(matcher.group(1));
        StringBuilder out = new StringBuilder();
        while (row.find()) {
            out.append(out.length() == 0 ? "" : "/").append(row.group(1));
        }
        return out.toString();
    }

    private static void assertPng16(String id) throws IOException {
        byte[] png = Files.readAllBytes(ASSETS.resolve("textures/item/" + id + ".png"));
        assertEquals(0x89, png[0] & 0xFF, id + " is a PNG");
        int width = ((png[16] & 0xFF) << 24) | ((png[17] & 0xFF) << 16) | ((png[18] & 0xFF) << 8) | (png[19] & 0xFF);
        int height = ((png[20] & 0xFF) << 24) | ((png[21] & 0xFF) << 16) | ((png[22] & 0xFF) << 8) | (png[23] & 0xFF);
        assertEquals(16, width, id);
        assertEquals(16, height, id);
    }

    @Test
    void modelsTexturesRecipesExist() throws IOException {
        for (String id : new String[] {"oxygen_tank", "oxygen_pipe"}) {
            String model = read(ASSETS.resolve("models/item/" + id + ".json"));
            assertTrue(model.contains("\"minecraft:item/generated\"") && model.contains("\"mcfloatingbackpack:item/" + id + "\""));
            assertTrue(Files.exists(DATA.resolve("recipe/" + id + ".json")));
            assertPng16(id);
        }
    }

    @Test
    void recipesMatchContract() throws IOException {
        String tank = read(DATA.resolve("recipe/oxygen_tank.json"));
        assertEquals("AAA/ABA/AAA", pattern(tank));
        assertTrue(tank.contains("\"minecraft:gold_ingot\"") && tank.contains("\"minecraft:glass_bottle\""));
        String pipe = read(DATA.resolve("recipe/oxygen_pipe.json"));
        assertEquals(" I / C / G ", pattern(pipe));
        assertTrue(pipe.contains("\"minecraft:iron_ingot\"")
                && pipe.contains("\"minecraft:glass_bottle\"")
                && pipe.contains("\"minecraft:gold_ingot\""));
    }

    @Test
    void neverTrashAndNamesHaveNoTierPrefix() throws IOException {
        String tag = read(DATA.resolve("tags/item/never_trash.json"));
        assertTrue(tag.contains("\"mcfloatingbackpack:oxygen_tank\""));
        assertTrue(tag.contains("\"mcfloatingbackpack:oxygen_pipe\""));
        for (String lang : new String[] {"zh_cn.json", "en_us.json"}) {
            String json = read(ASSETS.resolve("lang/" + lang));
            assertTrue(json.contains("\"item.mcfloatingbackpack.oxygen_tank\""));
            assertTrue(json.contains("\"item.mcfloatingbackpack.oxygen_pipe\""));
            assertFalse(json.contains("金氧气罐") || json.contains("Gold Oxygen Tank"));
            assertTrue(json.contains("\"message.mcfloatingbackpack.limit.oxygen_tank\""));
            assertTrue(json.contains("\"message.mcfloatingbackpack.oxygen.no_tank\""));
            assertTrue(json.contains("\"message.mcfloatingbackpack.oxygen.air_full\""));
        }
        String zh = read(ASSETS.resolve("lang/zh_cn.json"));
        assertTrue(zh.contains("\"氧气罐\""));
        assertTrue(zh.contains("\"氧气管\""));
        String en = read(ASSETS.resolve("lang/en_us.json"));
        assertTrue(en.contains("\"Oxygen Tank\""));
        assertTrue(en.contains("\"Oxygen Pipe\""));
    }
}
