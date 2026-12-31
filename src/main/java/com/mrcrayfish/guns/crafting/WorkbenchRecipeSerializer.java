package com.mrcrayfish.guns.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class WorkbenchRecipeSerializer implements RecipeSerializer<WorkbenchRecipe>
{
    @Override
    public MapCodec<WorkbenchRecipe> codec()
    {
        return WorkbenchRecipe.CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, WorkbenchRecipe> streamCodec()
    {
        return WorkbenchRecipe.STREAM_CODEC;
    }
}
