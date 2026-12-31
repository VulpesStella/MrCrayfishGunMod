package com.mrcrayfish.guns.client;

import com.mrcrayfish.guns.Reference;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class PackHandler
{
    public static void register()
    {
        ResourceManagerHelper.registerBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "cgm_pbr"), FabricLoader.getInstance().getModContainer(Reference.MOD_ID).orElseThrow(), Component.translatable("pack.cgm.pbr.title"), ResourcePackActivationType.NORMAL);
    }
}
