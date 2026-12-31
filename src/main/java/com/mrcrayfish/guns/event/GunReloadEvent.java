package com.mrcrayfish.guns.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Fired when a player starts to reload a gun, on both logical sides.
 */
public final class GunReloadEvent
{
    /** Return false to cancel the reload. */
    public static final Event<Pre> PRE = EventFactory.createArrayBacked(Pre.class, listeners -> (player, stack) -> {
        for(Pre listener : listeners)
        {
            if(!listener.allowReload(player, stack))
                return false;
        }
        return true;
    });

    public static final Event<Post> POST = EventFactory.createArrayBacked(Post.class, listeners -> (player, stack) -> {
        for(Post listener : listeners)
        {
            listener.onReload(player, stack);
        }
    });

    private GunReloadEvent() {}

    @FunctionalInterface
    public interface Pre
    {
        boolean allowReload(Player player, ItemStack stack);
    }

    @FunctionalInterface
    public interface Post
    {
        void onReload(Player player, ItemStack stack);
    }
}
