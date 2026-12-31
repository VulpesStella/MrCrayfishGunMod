package com.mrcrayfish.guns;

import com.mrcrayfish.guns.client.ClientHandler;
import net.fabricmc.api.ClientModInitializer;

public class CgmFabricClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        ClientHandler.init();
    }
}
