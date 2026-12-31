package com.mrcrayfish.guns.init;

import com.mrcrayfish.guns.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import com.mrcrayfish.guns.blockentity.WorkbenchBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModTileEntities
{
    public static final BlockEntityType<WorkbenchBlockEntity> WORKBENCH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "workbench"),
            BlockEntityType.Builder.of(WorkbenchBlockEntity::new, ModBlocks.WORKBENCH).build(null));

    public static void register() {}
}
