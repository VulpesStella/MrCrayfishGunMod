package com.mrcrayfish.guns.crafting;

import com.mrcrayfish.guns.init.ModRecipeTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;
import java.util.stream.Collectors;

/**
 * Author: MrCrayfish
 */
public class WorkbenchRecipes
{
    public static boolean isEmpty(Level world)
    {
        return world.getRecipeManager().getRecipes().stream()
                .noneMatch(recipe -> recipe.value().getType() == ModRecipeTypes.WORKBENCH);
    }

    public static NonNullList<WorkbenchRecipe> getAll(Level world)
    {
        return world.getRecipeManager().getRecipes().stream()
                .filter(recipe -> recipe.value().getType() == ModRecipeTypes.WORKBENCH)
                .map(recipe -> ((WorkbenchRecipe) recipe.value()).setId(recipe.id()))
                .collect(Collectors.toCollection(NonNullList::create));
    }

    @Nullable
    public static WorkbenchRecipe getRecipeById(Level world, ResourceLocation id)
    {
        return world.getRecipeManager().getRecipes().stream()
                .filter(recipe -> recipe.value().getType() == ModRecipeTypes.WORKBENCH)
                .filter(recipe -> recipe.id().equals(id))
                .map(recipe -> ((WorkbenchRecipe) recipe.value()).setId(recipe.id()))
                .findFirst().orElse(null);
    }
}
