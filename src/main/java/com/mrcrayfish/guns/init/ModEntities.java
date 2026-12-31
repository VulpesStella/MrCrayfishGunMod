package com.mrcrayfish.guns.init;

import com.mrcrayfish.guns.Reference;
import com.mrcrayfish.guns.entity.GrenadeEntity;
import com.mrcrayfish.guns.entity.MissileEntity;
import com.mrcrayfish.guns.entity.ProjectileEntity;
import com.mrcrayfish.guns.entity.ThrowableGrenadeEntity;
import com.mrcrayfish.guns.entity.ThrowableStunGrenadeEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;

import java.util.function.BiFunction;

/**
 * Author: MrCrayfish
 */
public class ModEntities
{
    public static final EntityType<ProjectileEntity> PROJECTILE = registerProjectile("projectile", ProjectileEntity::new);
    public static final EntityType<GrenadeEntity> GRENADE = registerBasic("grenade", GrenadeEntity::new);
    public static final EntityType<MissileEntity> MISSILE = registerBasic("missile", MissileEntity::new);
    public static final EntityType<ThrowableGrenadeEntity> THROWABLE_GRENADE = registerBasic("throwable_grenade", ThrowableGrenadeEntity::new);
    public static final EntityType<ThrowableStunGrenadeEntity> THROWABLE_STUN_GRENADE = registerBasic("throwable_stun_grenade", ThrowableStunGrenadeEntity::new);

    public static void register()
    {
        /* NeoForge onRemovedFromLevel: tells clients to drop the bullet trail */
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) ->
        {
            if(entity instanceof ProjectileEntity projectile)
            {
                projectile.onRemovedFromLevel();
            }
        });
    }

    private static <T extends Entity> EntityType<T> register(String id, EntityType.Builder<T> builder)
    {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, id), builder.build(null)); // null id: no vanilla data fixer lookup (Fabric API allows it)
    }

    private static <T extends Entity> EntityType<T> registerBasic(String id, BiFunction<EntityType<T>, Level, T> function)
    {
        return register(id, EntityType.Builder.<T>of(function::apply, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(100)
                .updateInterval(1)
                .noSummon()
                .fireImmune());
    }

    /**
     * Entity registration that prevents the entity from being sent and tracked by clients. Projectiles
     * are rendered separately from Minecraft's entity rendering system and their logic is handled
     * exclusively by the server, why send them to the client. Projectiles also have very short time
     * in the world and are spawned many times a tick. There is no reason to send unnecessary packets
     * when it can be avoided to drastically improve the performance of the game.
     *
     * @param id       the id of the projectile
     * @param function the factory to spawn the projectile for the server
     * @param <T>      an entity that is a projectile entity
     * @return A registry object containing the new entity type
     */
    private static <T extends ProjectileEntity> EntityType<T> registerProjectile(String id, BiFunction<EntityType<T>, Level, T> function)
    {
        return register(id, EntityType.Builder.<T>of(function::apply, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(0)
                .noSummon()
                .fireImmune());
    }
}
