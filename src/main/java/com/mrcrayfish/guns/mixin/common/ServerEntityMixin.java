package com.mrcrayfish.guns.mixin.common;

import com.mrcrayfish.guns.entity.ProjectileEntity;
import com.mrcrayfish.guns.entity.ThrowableItemEntity;
import com.mrcrayfish.guns.network.SpawnDataPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Sends the extra spawn data in the same bundle as the spawn packet, so the client never ticks without it
 */
@Mixin(ServerEntity.class)
public class ServerEntityMixin
{
    @Shadow
    @Final
    private Entity entity;

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "sendPairingData", at = @At("TAIL"))
    private void sendSpawnData(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> consumer, CallbackInfo ci)
    {
        SpawnDataPayload payload = this.entity instanceof ProjectileEntity projectile ? SpawnDataPayload.of(projectile)
                : this.entity instanceof ThrowableItemEntity throwable ? SpawnDataPayload.of(throwable) : null;
        if(payload != null && ServerPlayNetworking.canSend(player, SpawnDataPayload.TYPE))
        {
            consumer.accept((Packet) ServerPlayNetworking.createS2CPacket(payload));
        }
    }
}
