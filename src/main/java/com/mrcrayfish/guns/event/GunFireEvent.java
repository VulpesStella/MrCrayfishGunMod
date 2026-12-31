package com.mrcrayfish.guns.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Fired when a player shoots a gun, on both logical sides.
 */
public final class GunFireEvent
{
    /** Return false to cancel the shot. */
    public static final Event<Pre> PRE = EventFactory.createArrayBacked(Pre.class, listeners -> (player, stack) -> {
        for(Pre listener : listeners)
        {
            if(!listener.allowFire(player, stack))
                return false;
        }
        return true;
    });

    public static final Event<Post> POST = EventFactory.createArrayBacked(Post.class, listeners -> (player, stack) -> {
        for(Post listener : listeners)
        {
            listener.onFire(player, stack);
        }
    });

    private GunFireEvent() {}

    @FunctionalInterface
    public interface Pre
    {
        boolean allowFire(Player player, ItemStack stack);
    }

    @FunctionalInterface
    public interface Post
    {
        void onFire(Player player, ItemStack stack);
    }
}
