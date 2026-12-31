package com.mrcrayfish.guns.mixin.client;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import com.mrcrayfish.guns.client.handler.ShootingHandler;
import com.llamalad7.mixinextras.sugar.Local;
import com.mrcrayfish.guns.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Author: MrCrayfish
 */
@Mixin(Minecraft.class)
public class MinecraftMixin
{
    @Redirect(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;itemUsed(Lnet/minecraft/world/InteractionHand;)V", ordinal = 0))
    private void cgm$suppressGunUseAnimation(ItemInHandRenderer renderer, InteractionHand hand)
    {
        Minecraft minecraft = (Minecraft) (Object) this;
        if(!(minecraft.player.getItemInHand(hand).getItem() instanceof GunItem))
        {
            renderer.itemUsed(hand);
        }
    }

    @Inject(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
    private void cgm$cancelUse(CallbackInfo ci, @Local InteractionHand hand)
    {
        if(ShootingHandler.get().shouldCancelUse(((Minecraft) (Object) this).player, hand))
        {
            ci.cancel();
        }
    }
}
