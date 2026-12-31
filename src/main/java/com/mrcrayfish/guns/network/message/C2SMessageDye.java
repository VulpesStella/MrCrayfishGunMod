package com.mrcrayfish.guns.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.guns.common.network.ServerPlayHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

/** Colour chosen in the attachments screen. piece: attachment slot, or -1 for the weapon. dye: dye id, or -1 to remove. */
public record C2SMessageDye(int piece, int dye)
{
    public static final StreamCodec<RegistryFriendlyByteBuf, C2SMessageDye> STREAM_CODEC =
            StreamCodec.of((buffer, message) -> { buffer.writeByte(message.piece); buffer.writeByte(message.dye); }, buffer -> new C2SMessageDye(buffer.readByte(), buffer.readByte()));

    public static void handle(C2SMessageDye message, MessageContext context)
    {
        context.execute(() ->
        {
            ServerPlayer player = context.getPlayer().filter(ServerPlayer.class::isInstance).map(ServerPlayer.class::cast).orElse(null);
            if(player != null && !player.isSpectator())
            {
                ServerPlayHandler.handleDye(player, message.piece, message.dye);
            }
        });
        context.setHandled(true);
    }
}
