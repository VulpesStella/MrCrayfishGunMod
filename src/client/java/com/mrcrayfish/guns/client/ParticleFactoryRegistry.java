package com.mrcrayfish.guns.client;

import com.mrcrayfish.guns.client.particle.BloodParticle;
import com.mrcrayfish.guns.client.particle.BulletHoleParticle;
import com.mrcrayfish.guns.client.particle.TrailParticle;
import com.mrcrayfish.guns.init.ModParticleTypes;

/**
 * Author: MrCrayfish
 */
public class ParticleFactoryRegistry
{
    public static void register()
    {
        var registry = net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry.getInstance();
        registry.register(ModParticleTypes.BULLET_HOLE, (typeIn, worldIn, x, y, z, xSpeed, ySpeed, zSpeed) -> new BulletHoleParticle(worldIn, x, y, z, typeIn.getDirection(), typeIn.getPos()));
        registry.register(ModParticleTypes.BLOOD, BloodParticle.Factory::new);
        registry.register(ModParticleTypes.TRAIL, TrailParticle.Factory::new);
    }
}
