package com.mrcrayfish.guns.common;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple system to run synchronized delayed tasks on the server thread.
 * <p>
 * Author: MrCrayfish
 */
public class DelayedTask
{
    private static final List<Impl> TASKS = new ArrayList<>();
    private static MinecraftServer server;

    public static void register()
    {
        ServerLifecycleEvents.SERVER_STARTED.register(started -> { server = started; TASKS.clear(); });
        ServerLifecycleEvents.SERVER_STOPPING.register(stopping -> { server = null; TASKS.clear(); });
        ServerTickEvents.END_SERVER_TICK.register(current -> TASKS.removeIf(task ->
        {
            if(task.tick() > current.getTickCount())
                return false;
            task.run().run();
            return true;
        }));
    }

    /** Runs the code after the given number of server ticks. Call on the server thread. */
    public static void runAfter(int ticks, Runnable run)
    {
        if(server != null)
            TASKS.add(new Impl(server.getTickCount() + ticks, run));
    }

    private record Impl(int tick, Runnable run) {}
}
