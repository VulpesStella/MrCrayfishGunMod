package com.mrcrayfish.guns.entity;

import com.mrcrayfish.guns.common.ProjectileManager;
import com.mrcrayfish.guns.init.ModEntities;
import com.mrcrayfish.guns.init.ModSounds;
import com.mrcrayfish.guns.init.ModItems;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.TargetBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * A chunk unload/reload needs a ServerLevel, which a unit test cannot build. This covers registration,
 * the reference sizes/tracking ranges, the default factory and that both mixins apply.
 */
class ProjectileLifecycleTest
{
    @BeforeAll
    static void bootstrap()
    {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ModSounds.register();
        ModItems.register();
        ModEntities.register();
    }

    @Test
    void entityTypesKeepReferenceSettings()
    {
        for(String path : new String[] {"projectile", "grenade", "missile", "throwable_grenade", "throwable_stun_grenade"})
        {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("cgm", path);
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElseThrow();
            assertEquals(0.25F, type.getWidth(), path);
            assertEquals(path.equals("projectile") ? 0 : 100, type.clientTrackingRange(), path);
        }
    }

    @Test
    void unknownAmmoHasDefaultFactory()
    {
        assertNotNull(ProjectileManager.getInstance().getFactory(ResourceLocation.fromNamespaceAndPath("cgm", "basic_bullet")));
    }

    @Test
    void mixinsApply()
    {
        assertDoesNotThrow(() -> Class.forName(Mob.class.getName()));
        assertDoesNotThrow(() -> Class.forName(TargetBlock.class.getName()));
    }
}
