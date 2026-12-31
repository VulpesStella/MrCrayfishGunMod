package com.mrcrayfish.guns.mixin.client;

import com.mrcrayfish.guns.client.handler.GunRenderingHandler;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin
{
    @Shadow
    @Final
    private Quaternionf rotation;

    @Inject(method = "setup", at = @At("TAIL"))
    private void cgm$applyRoll(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci)
    {
        this.rotation.rotateZ((float) Math.toRadians(-GunRenderingHandler.get().getCameraRoll(partialTick)));
    }
}
