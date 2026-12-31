package com.mrcrayfish.guns.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.guns.client.render.pose.BazookaPose;
import com.mrcrayfish.guns.client.render.pose.MiniGunPose;
import com.mrcrayfish.guns.client.render.pose.OneHandedPose;
import com.mrcrayfish.guns.client.render.pose.TwoHandedPose;
import com.mrcrayfish.guns.common.GripType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import java.util.Map;

/**
 * The client half of GripType, kept apart so the server never loads the poses
 */
public class GripAnimations
{
    private static final Map<GripType, IHeldAnimation> ANIMATIONS = Map.of(
            GripType.ONE_HANDED, new OneHandedPose(),
            GripType.TWO_HANDED, new TwoHandedPose(),
            GripType.MINI_GUN, new MiniGunPose(),
            GripType.BAZOOKA, new BazookaPose());

    public static IHeldAnimation get(GripType type)
    {
        return ANIMATIONS.getOrDefault(type, ANIMATIONS.get(GripType.ONE_HANDED));
    }

    /**
     * A common method to set up a transformation of the weapon onto the players' back.
     *
     * @param player      the player the weapon is being rendered on
     * @param poseStack the matrixstack get
     * @return if the weapon can render
     */
    public static boolean applyBackTransforms(Player player, PoseStack poseStack)
    {
        if(player.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.ELYTRA)
        {
            return false;
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(180F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180F));

        if(player.isCrouching())
        {
            poseStack.translate(0 * 0.0625, -7 * 0.0625, -4 * 0.0625);
            poseStack.mulPose(Axis.XP.rotationDegrees(30F));
        }
        else
        {
            poseStack.translate(0 * 0.0625, -5 * 0.0625, -2 * 0.0625);
        }

        if(!player.getItemBySlot(EquipmentSlot.CHEST).isEmpty())
        {
            poseStack.translate(0, 0, -1 * 0.0625);
        }

        poseStack.mulPose(Axis.ZP.rotationDegrees(-45F));
        poseStack.scale(0.5F, 0.5F, 0.5F);

        return true;
    }
}
