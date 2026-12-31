package com.mrcrayfish.guns.common;

import com.mrcrayfish.guns.annotation.Ignored;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

/**
 * Author: MrCrayfish
 */
public class CustomGun
{
    @Ignored
    public ItemStack model;
    public Gun gun;

    public ItemStack getModel()
    {
        return this.model;
    }

    public Gun getGun()
    {
        return this.gun;
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider)
    {
        CompoundTag compound = new CompoundTag();
        ItemStack.OPTIONAL_CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), this.model)
                .resultOrPartial(error -> {})
                .ifPresent(tag -> compound.put("Model", tag));
        compound.put("Gun", this.gun.serializeNBT());
        return compound;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compound)
    {
        this.model = ItemStack.OPTIONAL_CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), compound.get("Model"))
                .resultOrPartial(error -> {})
                .orElse(ItemStack.EMPTY);
        this.gun = Gun.create(compound.getCompound("Gun"));
    }
}
