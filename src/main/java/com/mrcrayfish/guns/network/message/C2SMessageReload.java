package com.mrcrayfish.guns.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.guns.common.network.ServerPlayHandler;
import com.mrcrayfish.guns.event.GunReloadEvent;
import com.mrcrayfish.guns.init.ModSyncedDataKeys;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * Author: MrCrayfish
 */
public class C2SMessageReload
{
    public static final StreamCodec<RegistryFriendlyByteBuf, C2SMessageReload> STREAM_CODEC = StreamCodec.of((buffer, message) -> encode(message, buffer), C2SMessageReload::decode);
    private boolean reload;

    public C2SMessageReload() {}

    public C2SMessageReload(boolean reload)
    {
        this.reload = reload;
    }
    public static void encode(C2SMessageReload message, RegistryFriendlyByteBuf buffer)
    {
        buffer.writeBoolean(message.reload);
    }
    public static C2SMessageReload decode(RegistryFriendlyByteBuf buffer)
    {
        return new C2SMessageReload(buffer.readBoolean());
    }
    public static void handle(C2SMessageReload message, MessageContext context)
    {
        context.execute(() ->
        {
            ServerPlayer player = context.getPlayer().filter(ServerPlayer.class::isInstance).map(ServerPlayer.class::cast).orElse(null);
            if(player != null && !player.isSpectator() && ServerPlayHandler.hasValidSlot(player))
            {
                ModSyncedDataKeys.RELOADING.setValue(player, message.reload); // This has to be set in order to verify the packet is sent if the event is cancelled
                if(!message.reload)
                    return;

                ItemStack gun = player.getMainHandItem();
                if(!GunReloadEvent.PRE.invoker().allowReload(player, gun))
                {
                    ModSyncedDataKeys.RELOADING.setValue(player, false);
                    return;
                }
                GunReloadEvent.POST.invoker().onReload(player, gun);
            }
        });
        context.setHandled(true);
    }
}
