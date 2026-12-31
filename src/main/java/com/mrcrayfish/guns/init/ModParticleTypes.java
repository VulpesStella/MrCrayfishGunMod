package com.mrcrayfish.guns.init;

import com.mrcrayfish.guns.Reference;
import com.mrcrayfish.guns.particles.BulletHoleData;
import com.mrcrayfish.guns.particles.TrailData;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Author: MrCrayfish
 */
public class ModParticleTypes
{
    public static final ParticleType<BulletHoleData> BULLET_HOLE = register("bullet_hole", new ParticleType<BulletHoleData>(false)
    {
        @Override
        public com.mojang.serialization.MapCodec<BulletHoleData> codec()
        {
            return BulletHoleData.CODEC;
        }

        @Override
        public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, BulletHoleData> streamCodec()
        {
            return BulletHoleData.STREAM_CODEC;
        }
    });
    public static final SimpleParticleType BLOOD = register("blood", new SimpleParticleType(true) {});
    public static final ParticleType<TrailData> TRAIL = register("trail", new ParticleType<TrailData>(false)
    {
        @Override
        public com.mojang.serialization.MapCodec<TrailData> codec()
        {
            return TrailData.CODEC;
        }

        @Override
        public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, TrailData> streamCodec()
        {
            return TrailData.STREAM_CODEC;
        }
    });

    private static <T extends ParticleType<?>> T register(String id, T type)
    {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, id), type);
    }

    public static void register() {}
}
