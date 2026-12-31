package com.mrcrayfish.guns;

import com.mrcrayfish.framework.api.FrameworkAPI;
import com.mrcrayfish.guns.common.CustomGunLoader;
import com.mrcrayfish.guns.common.NetworkGunManager;
import com.mrcrayfish.guns.common.ProjectileManager;
import com.mrcrayfish.guns.common.DelayedTask;
import com.mrcrayfish.guns.common.ReloadTracker;
import com.mrcrayfish.guns.common.SpreadTracker;
import com.mrcrayfish.guns.entity.GrenadeEntity;
import com.mrcrayfish.guns.entity.MissileEntity;
import com.mrcrayfish.guns.init.ModEffects;
import com.mrcrayfish.guns.init.ModEntities;
import com.mrcrayfish.guns.init.ModItems;
import com.mrcrayfish.guns.init.ModParticleTypes;
import com.mrcrayfish.guns.init.ModSounds;
import com.mrcrayfish.guns.init.ModSyncedDataKeys;
import com.mrcrayfish.guns.network.PacketHandler;
import com.mrcrayfish.guns.network.SpawnDataPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CgmFabric implements ModInitializer {
    public static final String MOD_ID = "cgm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Config.load();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(com.mrcrayfish.guns.util.StackData::setServer);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> com.mrcrayfish.guns.util.StackData.setServer(null));
        ModSounds.register();
        ModItems.register();
        com.mrcrayfish.guns.init.ModBlocks.register();
        com.mrcrayfish.guns.init.ModTileEntities.register();
        com.mrcrayfish.guns.init.ModContainers.register();
        com.mrcrayfish.guns.init.ModRecipeTypes.register();
        com.mrcrayfish.guns.init.ModRecipeSerializers.register();
        ModEffects.register();
        ModParticleTypes.register();
        ModEntities.register();
        ProjectileManager.getInstance().registerFactory(ModItems.GRENADE, (world, entity, weapon, item, modifiedGun) -> new GrenadeEntity(ModEntities.GRENADE, world, entity, weapon, item, modifiedGun));
        ProjectileManager.getInstance().registerFactory(ModItems.MISSILE, (world, entity, weapon, item, modifiedGun) -> new MissileEntity(ModEntities.MISSILE, world, entity, weapon, item, modifiedGun));
        PacketHandler.init();
        PayloadTypeRegistry.playS2C().register(SpawnDataPayload.TYPE, SpawnDataPayload.STREAM_CODEC);
        FrameworkAPI.registerSyncedDataKey(ModSyncedDataKeys.AIMING);
        FrameworkAPI.registerSyncedDataKey(ModSyncedDataKeys.RELOADING);
        FrameworkAPI.registerSyncedDataKey(ModSyncedDataKeys.SHOOTING);
        NetworkGunManager.register();
        CustomGunLoader.register();
        SpreadTracker.register();
        ReloadTracker.register();
        DelayedTask.register();
        LOGGER.info("CGM Fabric: items, sounds, entities and network registered");
    }
}
