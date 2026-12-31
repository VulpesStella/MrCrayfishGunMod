package com.mrcrayfish.guns.client.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mrcrayfish.guns.client.BulletTrail;
import com.mrcrayfish.guns.client.GunRenderType;
import com.mrcrayfish.guns.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * Author: MrCrayfish
 */
public class BulletTrailRenderingHandler
{
    private static BulletTrailRenderingHandler instance;

    public static BulletTrailRenderingHandler get()
    {
        if(instance == null)
        {
            instance = new BulletTrailRenderingHandler();
        }
        return instance;
    }

    private Map<Integer, BulletTrail> bullets = new HashMap<>();

    private Entity lastPlayer;

    private BulletTrailRenderingHandler() {}

    /**
     * Adds a bullet trail to render into the world
     *
     * @param trail the bullet trail get
     */
    public void add(BulletTrail trail)
    {
        // Prevents trails being added when not in a world
        Level world = Minecraft.getInstance().level;
        if(world != null)
        {
            this.bullets.put(trail.getEntityId(), trail);
        }
    }

    /**
     * Removes the bullet for the given entity id.
     *
     * @param entityId the entity id of the bullet
     */
    public void remove(int entityId)
    {
        this.bullets.remove(entityId);
    }

    public void onClientTick()
    {
        /* The player instance changes on respawn and on dimension change */
        Entity player = Minecraft.getInstance().player;
        if(player != this.lastPlayer)
        {
            this.lastPlayer = player;
            this.bullets.clear();
        }

        Level world = Minecraft.getInstance().level;
        if(world != null)
        {
            this.bullets.values().forEach(BulletTrail::tick);
            this.bullets.values().removeIf(BulletTrail::isDead);
        }
        else if(!this.bullets.isEmpty())
        {
            this.bullets.clear();
        }
    }

    public void render(float partialTicks)
    {
        if(this.bullets.isEmpty())
            return;

        /* The camera rotation is already in the model view matrix */
        PoseStack stack = new PoseStack();
        for(BulletTrail bulletTrail : this.bullets.values())
        {
            this.renderBulletTrail(bulletTrail, stack, partialTicks);
        }
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
    }

    public void clear()
    {
        this.bullets.clear();
    }

    private void renderBulletTrail(BulletTrail trail, PoseStack poseStack, float deltaTicks)
    {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = mc.getCameraEntity();
        if(entity == null || trail.isDead())
            return;

        poseStack.pushPose();

        Vec3 view = mc.gameRenderer.getMainCamera().getPosition();
        Vec3 position = trail.getPosition();
        Vec3 motion = trail.getMotion();
        double bulletX = position.x + motion.x * deltaTicks;
        double bulletY = position.y + motion.y * deltaTicks;
        double bulletZ = position.z + motion.z * deltaTicks;
        poseStack.translate(bulletX - view.x(), bulletY - view.y(), bulletZ - view.z());

        poseStack.mulPose(Axis.YP.rotationDegrees(trail.getYaw()));
        poseStack.mulPose(Axis.XP.rotationDegrees(-trail.getPitch() + 90));

        Vec3 motionVec = new Vec3(motion.x, motion.y, motion.z);
        float trailLength = (float) (motionVec.length() * trail.getTrailLengthMultiplier());
        float red = (float) (trail.getTrailColor() >> 16 & 255) / 255.0F;
        float green = (float) (trail.getTrailColor() >> 8 & 255) / 255.0F;
        float blue = (float) (trail.getTrailColor() & 255) / 255.0F;
        float alpha = 0.3F;

        // Prevents the trail length from being longer than the distance to shooter
        Entity shooter = trail.getShooter();
        if(shooter != null)
        {
            trailLength = (float) Math.min(trailLength, shooter.getEyePosition(deltaTicks).distanceTo(new Vec3(bulletX,bulletY, bulletZ)));
        }

        Matrix4f matrix4f = poseStack.last().pose();
        MultiBufferSource.BufferSource renderTypeBuffer = mc.renderBuffers().bufferSource();

        if(trail.isTrailVisible())
        {
            RenderType bulletType = GunRenderType.getBulletTrail();
            VertexConsumer builder = renderTypeBuffer.getBuffer(bulletType);
            builder.addVertex(matrix4f, 0, 0, -0.035F).setColor(red, green, blue, alpha).setLight(15728880);
            builder.addVertex(matrix4f, 0, 0, 0.035F).setColor(red, green, blue, alpha).setLight(15728880);
            builder.addVertex(matrix4f, 0, -trailLength, 0).setColor(red, green, blue, alpha).setLight(15728880);
            builder.addVertex(matrix4f, 0, -trailLength, 0).setColor(red, green, blue, alpha).setLight(15728880);
            builder.addVertex(matrix4f, -0.035F, 0, 0).setColor(red, green, blue, alpha).setLight(15728880);
            builder.addVertex(matrix4f, 0.035F, 0, 0).setColor(red, green, blue, alpha).setLight(15728880);
            builder.addVertex(matrix4f, 0, -trailLength, 0).setColor(red, green, blue, alpha).setLight(15728880);
            builder.addVertex(matrix4f, 0, -trailLength, 0).setColor(red, green, blue, alpha).setLight(15728880);
            Minecraft.getInstance().renderBuffers().bufferSource().endBatch(bulletType);
        }

        if(!trail.getItem().isEmpty())
        {
            poseStack.mulPose(Axis.YP.rotationDegrees((trail.getAge() + deltaTicks) * (float) 50));
            poseStack.scale(0.275F, 0.275F, 0.275F);

            int combinedLight = LevelRenderer.getLightColor(entity.level(), BlockPos.containing(entity.position()));
            ItemStack stack = trail.getItem();
            RenderUtil.renderModel(stack, ItemDisplayContext.NONE, poseStack, renderTypeBuffer, combinedLight, OverlayTexture.NO_OVERLAY, null, null);
        }

        poseStack.popPose();
    }
}
