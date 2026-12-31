package com.mrcrayfish.guns;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest
{
    @TempDir
    Path dir;

    @Test
    void writesDefaultsReadsChangesAndSurvivesGarbage() throws Exception
    {
        Path file = dir.resolve("cgm.json");
        Config.load(file);
        assertTrue(Files.exists(file));
        assertTrue(Config.get().gameplay.enableHeadShots);

        Files.writeString(file, "{\"gameplay\":{\"enableHeadShots\":false}}");
        Config.load(file);
        assertFalse(Config.get().gameplay.enableHeadShots);
        assertEquals(1.25, Config.get().gameplay.headShotDamageMultiplier);
        assertTrue(Config.get().aggroMobs.enabled);

        Files.writeString(file, "not json");
        Config.load(file);
        assertTrue(Config.get().gameplay.enableHeadShots);
        assertEquals("not json", Files.readString(file));
    }
}
