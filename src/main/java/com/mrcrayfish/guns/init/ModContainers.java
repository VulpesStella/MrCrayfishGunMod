package com.mrcrayfish.guns.init;

import com.mrcrayfish.guns.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import com.mrcrayfish.guns.blockentity.WorkbenchBlockEntity;
import com.mrcrayfish.guns.common.container.WorkbenchContainer;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;

public class ModContainers
{
    public static final MenuType<WorkbenchContainer> WORKBENCH = Registry.register(BuiltInRegistries.MENU, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "workbench"),
            new ExtendedScreenHandlerType<>((windowId, playerInventory, pos) ->
                    new WorkbenchContainer(windowId, playerInventory, (WorkbenchBlockEntity) playerInventory.player.level().getBlockEntity(pos)), BlockPos.STREAM_CODEC));

    public static final MenuType<com.mrcrayfish.guns.common.container.AttachmentContainer> ATTACHMENTS = Registry.register(BuiltInRegistries.MENU, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "attachments"),
            new MenuType<>(com.mrcrayfish.guns.common.container.AttachmentContainer::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));

    public static void register() {}
}
