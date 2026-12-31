package com.mrcrayfish.guns.client;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import com.mrcrayfish.guns.client.render.entity.GrenadeRenderer;
import com.mrcrayfish.guns.client.render.entity.MissileRenderer;
import com.mrcrayfish.guns.client.render.entity.ProjectileRenderer;
import com.mrcrayfish.guns.client.render.entity.ThrowableGrenadeRenderer;
import com.mrcrayfish.guns.init.ModEntities;

/**
 * Author: MrCrayfish
 */
public class GunEntityRenderers
{
    public static void register()
    {
        EntityRendererRegistry.register(ModEntities.PROJECTILE, ProjectileRenderer::new);
        EntityRendererRegistry.register(ModEntities.GRENADE, GrenadeRenderer::new);
        EntityRendererRegistry.register(ModEntities.MISSILE, MissileRenderer::new);
        EntityRendererRegistry.register(ModEntities.THROWABLE_GRENADE, ThrowableGrenadeRenderer::new);
        EntityRendererRegistry.register(ModEntities.THROWABLE_STUN_GRENADE, ThrowableGrenadeRenderer::new);
    }
}
