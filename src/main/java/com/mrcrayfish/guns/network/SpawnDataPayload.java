package com.mrcrayfish.guns.network;

import com.mrcrayfish.guns.Reference;
import com.mrcrayfish.guns.entity.ISpawnData;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * The data stays as bytes because the entity only exists on the client thread
 */
public record SpawnDataPayload(int entityId, byte[] data) implements CustomPacketPayload
{
    public static final Type<SpawnDataPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "spawn_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpawnDataPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SpawnDataPayload::entityId,
            ByteBufCodecs.BYTE_ARRAY, SpawnDataPayload::data,
            SpawnDataPayload::new);

    public static <T extends Entity & ISpawnData> SpawnDataPayload of(T entity)
    {
        return new SpawnDataPayload(entity.getId(), write(entity, entity.registryAccess()));
    }

    static byte[] write(ISpawnData source, RegistryAccess access)
    {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
        source.writeSpawnData(buffer);
        return ByteBufUtil.getBytes(buffer);
    }

    public void apply(ISpawnData target, RegistryAccess access)
    {
        target.readSpawnData(new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(this.data), access));
    }

    @Override
    public Type<SpawnDataPayload> type()
    {
        return TYPE;
    }
}
