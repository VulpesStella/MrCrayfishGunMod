package com.mrcrayfish.guns.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.guns.client.handler.GunRenderingHandler;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Author: MrCrayfish
 */
public class GunItemStackRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer
{
    @Override
    public void render(ItemStack stack, ItemDisplayContext display, PoseStack poseStack, MultiBufferSource source, int light, int overlay)
    {
        // Hack to remove transforms created by ItemRenderer#render
        poseStack.popPose();

        poseStack.pushPose();
        {
            Minecraft mc = Minecraft.getInstance();
            if(display == ItemDisplayContext.GROUND)
            {
                GunRenderingHandler.get().applyWeaponScale(stack, poseStack);
            }
            // Only other mods ask for NONE (Traveler's Backpack tool slots). They tilt for a diagonal
            // tool sprite, so lay the barrel along that diagonal.
            if(display == ItemDisplayContext.NONE)
            {
                poseStack.mulPose(Axis.ZP.rotationDegrees(45F));
                poseStack.mulPose(Axis.YP.rotationDegrees(-90F));
                poseStack.scale(1.4F, 1.4F, 1.4F);
            }
            GunRenderingHandler.get().renderWeapon(mc.player, stack, display, poseStack, source, light, Minecraft.getInstance().getTimer().getGameTimeDeltaTicks());
        }
        poseStack.popPose();

        // Push the stack again since we popped the pose prior
        poseStack.pushPose();
    }
}
