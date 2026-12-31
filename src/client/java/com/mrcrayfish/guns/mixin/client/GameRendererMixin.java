package com.mrcrayfish.guns.mixin.client;

import net.minecraft.client.Camera;
import com.mrcrayfish.guns.client.handler.RecoilHandler;
import com.mrcrayfish.guns.client.handler.GunRenderingHandler;
import com.mrcrayfish.guns.client.handler.AimingHandler;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.Window;
import com.mrcrayfish.guns.client.ClientSettings;
import com.mrcrayfish.guns.init.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private void cgm$renderBlindedOverlay(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null)
        {
            return;
        }

        MobEffectInstance effect = player.getEffect(ModEffects.BLINDED);
        if (effect != null)
        {
            // Render white screen-filling overlay at full alpha effect when duration is above threshold
            // When below threshold, fade to full transparency as duration approaches 0
            float percent = Math.min((effect.getDuration() / (float) ClientSettings.alphaFadeThreshold), 1);
            Window window = minecraft.getWindow();
            GuiGraphics graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
            graphics.fill(0, 0, window.getScreenWidth(), window.getScreenHeight(), ((int) (percent * ClientSettings.alphaOverlay + 0.5) << 24) | 16777215);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void cgm$beforeFrame(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        AimingHandler.get().onRenderFrame(deltaTracker);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void cgm$afterFrame(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        RecoilHandler.get().onRenderTick();
    }

    /* The level uses the configured FOV, the first person hand a fixed one */
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private double cgm$modifyFov(double fov, Camera camera, float partialTick, boolean useConfiguredFov) {
        return useConfiguredFov ? AimingHandler.get().onFovUpdate(fov) : GunRenderingHandler.get().onComputeFov(fov);
    }
}
