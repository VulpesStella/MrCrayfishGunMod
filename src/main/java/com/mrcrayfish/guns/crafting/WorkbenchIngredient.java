package com.mrcrayfish.guns.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.Optional;

/** An ingredient with a count, in the same JSON shape as the upstream recipes: {"item"|"tag": id, "count": n}. */
public record WorkbenchIngredient(Optional<ResourceLocation> item, Optional<ResourceLocation> tag, int count)
{
    public static final Codec<WorkbenchIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.optionalFieldOf("item").forGetter(WorkbenchIngredient::item),
            ResourceLocation.CODEC.optionalFieldOf("tag").forGetter(WorkbenchIngredient::tag),
            Codec.INT.optionalFieldOf("count", 1).forGetter(WorkbenchIngredient::count)
    ).apply(instance, WorkbenchIngredient::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkbenchIngredient> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), WorkbenchIngredient::item,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), WorkbenchIngredient::tag,
            ByteBufCodecs.VAR_INT, WorkbenchIngredient::count,
            WorkbenchIngredient::new);

    private Ingredient ingredient()
    {
        if(this.tag.isPresent())
            return Ingredient.of(TagKey.create(Registries.ITEM, this.tag.get()));
        return this.item.map(id -> Ingredient.of(BuiltInRegistries.ITEM.get(id))).orElse(Ingredient.EMPTY);
    }

    public int getCount()
    {
        return this.count;
    }

    public boolean test(ItemStack stack)
    {
        return this.ingredient().test(stack);
    }

    public ItemStack[] getItems()
    {
        return this.ingredient().getItems();
    }
}
