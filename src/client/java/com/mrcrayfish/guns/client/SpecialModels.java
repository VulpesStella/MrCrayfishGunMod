package com.mrcrayfish.guns.client;

import com.mrcrayfish.framework.api.client.FrameworkClientAPI;
import com.mrcrayfish.guns.Reference;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Author: MrCrayfish
 */
public enum SpecialModels
{
    ASSAULT_RIFLE("gun/assault_rifle"),
    BAZOOKA("gun/bazooka"),
    HEAVY_RIFLE("gun/heavy_rifle"),
    MACHINE_PISTOL("gun/machine_pistol"),
    PISTOL("gun/pistol"),
    RIFLE("gun/rifle"),
    SHOTGUN("gun/shotgun"),
    FLAME("flame"),
    MINI_GUN_BASE("mini_gun_base"),
    MINI_GUN_BARRELS("mini_gun_barrels"),
    GRENADE_LAUNCHER_BASE("grenade_launcher_base"),
    GRENADE_LAUNCHER_CYLINDER("grenade_launcher_cylinder");

    /**
     * The item model in the [MOD_ID]/models/special/[NAME] folder. Must be registered during client init.
     */
    private final Supplier<BakedModel> model;

    /**
     * @param modelName name of the model file
     */
    SpecialModels(String modelName)
    {
        this.model = FrameworkClientAPI.registerStandaloneModel(FrameworkClientAPI.createModelResourceLocation(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "special/" + modelName)));
    }

    /**
     * Gets the model
     *
     * @return isolated model
     */
    public BakedModel getModel()
    {
        return this.model.get();
    }
}
