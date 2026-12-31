package com.mrcrayfish.guns.mixin.client;

import com.mrcrayfish.guns.client.handler.SoundHandler;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SoundEngine.class)
public class SoundEngineMixin
{
    @ModifyVariable(method = "play", at = @At("HEAD"), argsOnly = true)
    private SoundInstance cgm$muteSound(SoundInstance sound)
    {
        return SoundHandler.get().lowerInitialVolume((SoundEngine) (Object) this, sound);
    }
}
