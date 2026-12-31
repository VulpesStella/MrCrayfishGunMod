package com.mrcrayfish.guns.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;

/**
 * Extra data sent to a client right after the entity spawns there (NeoForge IEntityWithComplexSpawn)
 */
public interface ISpawnData
{
    void writeSpawnData(RegistryFriendlyByteBuf buffer);

    void readSpawnData(RegistryFriendlyByteBuf buffer);
}
