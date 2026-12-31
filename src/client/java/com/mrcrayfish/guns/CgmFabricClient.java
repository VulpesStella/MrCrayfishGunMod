package com.mrcrayfish.guns;

import com.mrcrayfish.guns.client.ClientHandler;
import net.fabricmc.api.ClientModInitializer;

public class CgmFabricClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        com.mrcrayfish.guns.util.StackData.clientRegistries = () -> {
            var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
            return connection == null ? null : connection.registryAccess();
        };
        ClientHandler.init();
    }
}
