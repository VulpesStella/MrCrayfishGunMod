package com.mrcrayfish.guns.init;

import com.mrcrayfish.guns.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import com.mrcrayfish.guns.crafting.DyeItemRecipe;
import com.mrcrayfish.guns.crafting.WorkbenchRecipeSerializer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public class ModRecipeSerializers
{
    public static final RecipeSerializer<DyeItemRecipe> DYE_ITEM = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "dye_item"), new SimpleCraftingRecipeSerializer<>(DyeItemRecipe::new));
    public static final WorkbenchRecipeSerializer WORKBENCH = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "workbench"), new WorkbenchRecipeSerializer());

    public static void register() {}
}
