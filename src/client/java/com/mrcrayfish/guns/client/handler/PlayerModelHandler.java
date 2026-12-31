package com.mrcrayfish.guns.client.handler;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.guns.client.render.GripAnimations;
import com.mrcrayfish.guns.common.Gun;
import com.mrcrayfish.guns.item.GunItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Author: MrCrayfish
 */
public class PlayerModelHandler
{
    public static void preRender(AbstractClientPlayer player, float partialTick, PoseStack poseStack, MultiBufferSource source)
    {
        ItemStack heldItem = player.getMainHandItem();
        if(heldItem.getItem() instanceof GunItem gunItem)
        {
            Gun gun = gunItem.getModifiedGun(heldItem);
            GripAnimations.get(gun.getGeneral().getGripType()).applyPlayerPreRender(player, InteractionHand.MAIN_HAND, AimingHandler.get().getAimProgress(player, partialTick), poseStack, source);
        }
    }

    /* Makes sure the model part positions reset back to original definitions */
    public static void postRender(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model)
    {
        boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        model.rightArm.x = -5.0F;
        model.rightArm.y = slim ? 2.5F : 2.0F;
        model.rightArm.z = 0.0F;
        model.leftArm.x = 5.0F;
        model.leftArm.y = slim ? 2.5F : 2.0F;
        model.leftArm.z = 0.0F;
    }
}
