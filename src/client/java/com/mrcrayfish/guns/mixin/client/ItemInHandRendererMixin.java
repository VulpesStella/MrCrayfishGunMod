package com.mrcrayfish.guns.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.guns.client.handler.GunRenderingHandler;
import com.mrcrayfish.guns.client.handler.RecoilHandler;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin
{
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void cgm$renderGun(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack poseStack, MultiBufferSource source, int light, CallbackInfo ci)
    {
        /* The recoil has to be updated before the gun renders */
        RecoilHandler.get().onRenderHand(hand, stack);
        if(GunRenderingHandler.get().onRenderHand(poseStack, source, hand, stack, partialTick, light))
        {
            ci.cancel();
        }
    }
}
