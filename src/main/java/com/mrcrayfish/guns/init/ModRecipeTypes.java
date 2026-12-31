package com.mrcrayfish.guns.init;

import com.mrcrayfish.guns.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import com.mrcrayfish.guns.crafting.WorkbenchRecipe;
import net.minecraft.world.item.crafting.RecipeType;

public class ModRecipeTypes
{
    public static final RecipeType<WorkbenchRecipe> WORKBENCH = Registry.register(BuiltInRegistries.RECIPE_TYPE, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "workbench"), new RecipeType<WorkbenchRecipe>()
    {
        @Override
        public String toString()
        {
            return "cgm:workbench";
        }
    });

    public static void register() {}
}
