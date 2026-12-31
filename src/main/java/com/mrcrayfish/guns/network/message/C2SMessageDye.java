package com.mrcrayfish.guns.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.guns.common.network.ServerPlayHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

/** Colour chosen in the attachments screen: a dye id, or -1 to remove the colour. */
public record C2SMessageDye(int dye)
{
    public static final StreamCodec<RegistryFriendlyByteBuf, C2SMessageDye> STREAM_CODEC =
            StreamCodec.of((buffer, message) -> buffer.writeByte(message.dye), buffer -> new C2SMessageDye(buffer.readByte()));

    public static void handle(C2SMessageDye message, MessageContext context)
    {
        context.execute(() ->
        {
            ServerPlayer player = context.getPlayer().filter(ServerPlayer.class::isInstance).map(ServerPlayer.class::cast).orElse(null);
            if(player != null && !player.isSpectator())
            {
                ServerPlayHandler.handleDye(player, message.dye);
            }
        });
        context.setHandled(true);
    }
}
