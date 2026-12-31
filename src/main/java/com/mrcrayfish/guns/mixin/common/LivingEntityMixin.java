package com.mrcrayfish.guns.mixin.common;

import com.mrcrayfish.guns.entity.ProjectileEntity;
import com.mrcrayfish.guns.init.ModEffects;
import com.mrcrayfish.guns.item.GunItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Author: MrCrayfish
 */
@Mixin(LivingEntity.class)
public class LivingEntityMixin
{
    @Unique
    private DamageSource cgm$source;

    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private void capture(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir)
    {
        this.cgm$source = source;
    }

    @Redirect(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
    private void modifyApplyKnockbackArgs(LivingEntity instance, double strength, double x, double z)
    {
        double modified = strength;
        if(this.cgm$source.getDirectEntity() instanceof ProjectileEntity)
        {
            modified = com.mrcrayfish.guns.Config.get().gameplay.enableKnockback ? com.mrcrayfish.guns.Config.get().gameplay.knockbackStrength : 0.0;
        }
        instance.knockback(modified, x, z);
    }

    /* Guns never play the arm swing animation (NeoForge Item#onEntitySwing) */
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
    private void cancelGunSwing(InteractionHand hand, boolean updateSelf, CallbackInfo ci)
    {
        if(((LivingEntity) (Object) this).getItemInHand(hand).getItem() instanceof GunItem)
        {
            ci.cancel();
        }
    }

    @Redirect(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
    private boolean keepIncurableEffects(LivingEntity instance)
    {
        return ModEffects.removeCurableEffects(instance);
    }
}
