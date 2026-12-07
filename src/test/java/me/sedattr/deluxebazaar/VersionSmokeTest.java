package me.sedattr.deluxebazaar;

import me.sedattr.deluxebazaar.others.MaterialHelper;
import me.sedattr.deluxebazaar.others.VersionHelper;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VersionSmokeTest {
    @Test void parsing() {
        assertArrayEquals(new int[]{1, 8, 8}, VersionHelper.parse("1.8.8-R0.1-SNAPSHOT"));
        assertArrayEquals(new int[]{1, 12, 2}, VersionHelper.parse("1.12.2-R0.1-SNAPSHOT"));
        assertArrayEquals(new int[]{1, 21, 4}, VersionHelper.parse("1.21.4-R0.1-SNAPSHOT"));
        assertArrayEquals(new int[]{26, 1, 2}, VersionHelper.parse("26.1.2-R0.1-SNAPSHOT"));
        assertArrayEquals(new int[]{26, 3, 0}, VersionHelper.parse("26.3-R0.1-SNAPSHOT"));
        assertArrayEquals(new int[]{1, 16, 5}, VersionHelper.parse("1.16.5-R0.1-SNAPSHOT"));
        assertArrayEquals(new int[]{1, 20, 4}, VersionHelper.parse("1.20.4-R0.1-SNAPSHOT"));
        assertArrayEquals(new int[]{1, 21, 11}, VersionHelper.parse("1.21.11-R0.1-SNAPSHOT"));
        assertEquals(12, VersionHelper.legacy(VersionHelper.parse("1.12.2-R0.1")));
        assertEquals(16, VersionHelper.legacy(VersionHelper.parse("1.16.5-R0.1")));
        assertEquals(21, VersionHelper.legacy(VersionHelper.parse("1.21.11-R0.1")));
        assertEquals(126, VersionHelper.legacy(VersionHelper.parse("26.1.2-R0.1")));
        assertTrue(VersionHelper.isAtLeast(VersionHelper.parse("1.18.1-R0.1"), 1, 18, 1));
        assertFalse(VersionHelper.isAtLeast(VersionHelper.parse("1.16.5-R0.1"), 1, 18, 1));
        assertTrue(VersionHelper.isAtLeast(VersionHelper.parse("26.3-R0.1"), 1, 18, 1));
        assertEquals(8, VersionHelper.legacy(VersionHelper.parse("1.8.8-R0.1")));
        assertTrue(VersionHelper.legacy(VersionHelper.parse("26.3-R0.1")) > 21);
        assertTrue(VersionHelper.isAtLeast(VersionHelper.parse("26.1.2"), 1, 21, 4));
        assertFalse(VersionHelper.isAtLeast(VersionHelper.parse("1.20.4"), 1, 20, 5));
    }
    @Test void resourcesLoad() throws Exception {
        // every bundled yml must be strictly valid YAML (loadConfiguration would swallow errors)
        for (String name : new String[]{"/config.yml", "/messages.yml", "/items.yml", "/menus.yml", "/categories.yml", "/created_items.yml", "/data.yml", "/plugin.yml"}) {
            try (java.io.InputStream in = getClass().getResourceAsStream(name)) {
                assertNotNull(in, name);
                YamlConfiguration yaml = new YamlConfiguration();
                yaml.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                if (!name.equals("/data.yml") && !name.equals("/created_items.yml"))
                    assertFalse(yaml.getKeys(false).isEmpty(), name);
            }
        }
    }

    @Test void pluginYml() throws Exception {
        try (java.io.InputStream in = getClass().getResourceAsStream("/plugin.yml")) {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            assertEquals("1.13", yaml.getString("api-version"));
            assertTrue(yaml.getBoolean("folia-supported"));
        }
    }

    @Test void configVersionMatchesCode() throws Exception {
        try (java.io.InputStream in = getClass().getResourceAsStream("/config.yml")) {
            assertEquals(4.7, YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)).getDouble("file_versions"));
        }
        // DeluxeBazaar.java needs a running server to load, so its hardcoded value is read from the source
        String source = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/main/java/me/sedattr/deluxebazaar/DeluxeBazaar.java")), StandardCharsets.UTF_8);
        assertTrue(source.contains("fileVersions = 4.7;"));
    }

    @Test void refreshTimeKeyResolves() throws Exception {
        try (java.io.InputStream in = getClass().getResourceAsStream("/config.yml")) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
            assertTrue(yaml.getInt("item_price_changing.refresh.time", -1) > 0);
            assertTrue(yaml.getInt("item_price_changing.time", -1) > 0);
        }
    }

    @Test void materialsFailSoft() {
        assertNull(MaterialHelper.getMaterial("NOT_A_REAL_MATERIAL_XYZ"));
        assertNull(MaterialHelper.getMaterial(""));
        assertEquals(org.bukkit.Material.STONE, MaterialHelper.getMaterial("stone"));
    }
}
