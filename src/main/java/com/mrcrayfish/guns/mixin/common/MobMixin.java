package com.mrcrayfish.guns.mixin.common;

import com.mrcrayfish.guns.init.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A mob blinded by a stun grenade cannot acquire a target (NeoForge used LivingChangeTargetEvent).
 */
@Mixin(Mob.class)
public class MobMixin
{
    // TODO(config): stunGrenades.blind.blindMobs (default true)
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void cgm$blockTargetWhileBlinded(LivingEntity target, CallbackInfo ci)
    {
        if(target != null && ((Mob) (Object) this).hasEffect(ModEffects.BLINDED))
            ci.cancel();
    }
}
