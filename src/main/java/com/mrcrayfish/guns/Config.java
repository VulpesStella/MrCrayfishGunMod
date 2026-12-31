package com.mrcrayfish.guns;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Server side options, read once from config/cgm.json. Names and defaults follow the upstream
 * config; only keys the port actually reads are here.
 */
public class Config
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public Gameplay gameplay = new Gameplay();
    public Explosive grenades = new Explosive();
    public Explosive missiles = new Explosive();
    public StunGrenades stunGrenades = new StunGrenades();
    public AggroMobs aggroMobs = new AggroMobs();
    public ProjectileSpread projectileSpread = new ProjectileSpread();

    public static class Gameplay
    {
        public double growBoundingBoxAmount = 0.3;
        public boolean enableHeadShots = true;
        public double headShotDamageMultiplier = 1.25;
        public double criticalDamageMultiplier = 1.5;
        public boolean ignoreLeaves = true;
        public boolean enableKnockback = true;
        public double knockbackStrength = 0.15;
        public boolean projectileSlowDownInFluids = true;
        public boolean enableGlassBreaking = true;
        public boolean fragileBlockDrops = true;
        public double fragileBaseBreakChance = 1.0;
        public boolean setFireToBlocks = true;
        public int cooldownThreshold = 0;
        public double projectileTrackingRange = 200.0;
        public double gunShotMaxDistance = 100.0;
        public double reloadMaxDistance = 24.0;
    }

    public static class Explosive
    {
        public boolean enableBlockRemoval = false;
        public double explosionRadius = 5.0;
    }

    public static class StunGrenades
    {
        public boolean blindMobs = true;
    }

    public static class AggroMobs
    {
        public boolean enabled = true;
        public boolean angerHostileMobs = true;
        public double unsilencedRange = 20.0;
    }

    public static class ProjectileSpread
    {
        public int spreadThreshold = 300;
        public int maxCount = 10;
    }

    public static Config get()
    {
        return instance;
    }

    public static void load()
    {
        load(FabricLoader.getInstance().getConfigDir().resolve("cgm.json"));
    }

    /** Missing file: writes the defaults. Broken file: uses the defaults and leaves the file alone. */
    public static void load(Path file)
    {
        instance = new Config();
        try
        {
            if(Files.exists(file))
            {
                Config read = GSON.fromJson(Files.readString(file), Config.class);
                if(read != null)
                    instance = read;
            }
            else
            {
                Files.createDirectories(file.toAbsolutePath().getParent());
                Files.writeString(file, GSON.toJson(instance));
            }
        }
        catch(IOException | RuntimeException e)
        {
            CgmFabric.LOGGER.error("Could not read {}, using default settings", file, e);
        }
    }
}
