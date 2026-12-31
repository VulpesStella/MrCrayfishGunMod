package com.mrcrayfish.guns.mixin.client;

import com.mrcrayfish.guns.client.handler.CrosshairHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin
{
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void cgm$renderCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci)
    {
        if(CrosshairHandler.get().onRenderCrosshair(graphics, deltaTracker))
        {
            ci.cancel();
        }
    }
}
