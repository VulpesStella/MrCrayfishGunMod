package com.mrcrayfish.guns.event;

import com.mrcrayfish.guns.entity.ProjectileEntity;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.phys.HitResult;

/**
 * Fired on the server when a projectile hits (or misses) something. Return false to cancel the hit.
 */
public final class GunProjectileHitEvent
{
    public static final Event<Hit> EVENT = EventFactory.createArrayBacked(Hit.class, listeners -> (result, projectile) -> {
        for(Hit listener : listeners)
        {
            if(!listener.allowHit(result, projectile))
                return false;
        }
        return true;
    });

    private GunProjectileHitEvent() {}

    @FunctionalInterface
    public interface Hit
    {
        boolean allowHit(HitResult result, ProjectileEntity projectile);
    }
}
