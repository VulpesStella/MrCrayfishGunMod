package com.mrcrayfish.guns;

import com.mrcrayfish.guns.init.ModItems;
import com.mrcrayfish.guns.init.ModSounds;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistryTest
{
    @BeforeAll
    static void bootstrap()
    {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ModSounds.register();
        ModItems.register();
    }

    private static ResourceLocation id(String path)
    {
        return ResourceLocation.fromNamespaceAndPath("cgm", path);
    }

    @Test
    void itemsAreRegistered()
    {
        for(String path : new String[] {"pistol", "assault_rifle", "basic_bullet", "advanced_bullet", "silencer"})
            assertTrue(BuiltInRegistries.ITEM.containsKey(id(path)), path);
        assertEquals(24, BuiltInRegistries.ITEM.keySet().stream().filter(k -> k.getNamespace().equals("cgm")).count());
    }

    @Test
    void soundsAreRegistered()
    {
        assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(id("item.grenade.pin")));
        assertEquals(32, BuiltInRegistries.SOUND_EVENT.keySet().stream().filter(k -> k.getNamespace().equals("cgm")).count());
    }
}
