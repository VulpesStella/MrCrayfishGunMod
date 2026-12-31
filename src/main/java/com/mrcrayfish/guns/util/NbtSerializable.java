package com.mrcrayfish.guns.util;

import net.minecraft.nbt.Tag;

/**
 * Registry-independent NBT contract for CGM's primitive gun configuration data.
 */
public interface NbtSerializable<T extends Tag>
{
    T serializeNBT();

    void deserializeNBT(T tag);
}
