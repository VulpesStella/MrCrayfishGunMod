package com.mrcrayfish.guns.crafting;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.guns.init.ModRecipeSerializers;
import com.mrcrayfish.guns.init.ModRecipeTypes;
import com.mrcrayfish.guns.util.InventoryUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WorkbenchRecipe implements Recipe<RecipeInput>
{
    public static final MapCodec<WorkbenchRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.item),
            WorkbenchIngredient.CODEC.listOf().fieldOf("materials").forGetter(recipe -> recipe.materials)
    ).apply(instance, WorkbenchRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, WorkbenchRecipe> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, recipe -> recipe.item,
            WorkbenchIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), recipe -> recipe.materials,
            WorkbenchRecipe::new);

    private final ItemStack item;
    private final ImmutableList<WorkbenchIngredient> materials;
    @Nullable private ResourceLocation id;

    public WorkbenchRecipe(ItemStack item, List<WorkbenchIngredient> materials)
    {
        this.item = item;
        this.materials = ImmutableList.copyOf(materials);
    }

    public ItemStack getItem()
    {
        return this.item.copy();
    }

    public ImmutableList<WorkbenchIngredient> getMaterials()
    {
        return this.materials;
    }

    public ResourceLocation getId()
    {
        if(this.id == null) throw new IllegalStateException("Workbench recipe ID has not been assigned");
        return this.id;
    }

    public WorkbenchRecipe setId(ResourceLocation id)
    {
        this.id = id;
        return this;
    }

    @Override
    public boolean matches(RecipeInput input, Level level)
    {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider provider)
    {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider)
    {
        return this.item.copy();
    }

    @Override
    public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer()
    {
        return ModRecipeSerializers.WORKBENCH;
    }

    @Override
    public net.minecraft.world.item.crafting.RecipeType<? extends Recipe<RecipeInput>> getType()
    {
        return ModRecipeTypes.WORKBENCH;
    }

    public boolean hasMaterials(Player player)
    {
        return InventoryUtil.planPayment(player.getInventory().items, this.materials) != null;
    }

    public void consumeMaterials(Player player)
    {
        int[] take = InventoryUtil.planPayment(player.getInventory().items, this.materials);
        for(int i = 0; take != null && i < take.length; i++)
        {
            player.getInventory().items.get(i).shrink(take[i]);
        }
    }
}
