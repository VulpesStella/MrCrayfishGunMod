package com.mrcrayfish.guns.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.guns.client.handler.PlayerModelHandler;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin
{
    private static final String RENDER = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void cgm$preRender(AbstractClientPlayer player, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, CallbackInfo ci)
    {
        PlayerModelHandler.preRender(player, partialTick, poseStack, source);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void cgm$postRender(AbstractClientPlayer player, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, CallbackInfo ci)
    {
        PlayerModelHandler.postRender(player, ((PlayerRenderer) (Object) this).getModel());
    }
}
