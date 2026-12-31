package com.mrcrayfish.guns.mixin.client;

import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemInHandRenderer.class)
public interface ItemInHandRendererAccessor
{
    @Accessor("mainHandHeight")
    float cgm$getMainHandHeight();

    @Accessor("oMainHandHeight")
    float cgm$getPreviousMainHandHeight();
}
