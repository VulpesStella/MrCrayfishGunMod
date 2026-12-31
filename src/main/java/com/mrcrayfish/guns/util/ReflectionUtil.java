package com.mrcrayfish.guns.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import com.mrcrayfish.guns.mixin.common.TargetBlockInvoker;
import net.minecraft.world.level.block.TargetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Author: MrCrayfish
 */
public class ReflectionUtil
{
    public static int updateTargetBlock(TargetBlock block, LevelAccessor accessor, BlockState state, BlockHitResult result, Entity entity)
    {
        return TargetBlockInvoker.cgm$invokeUpdateRedstoneOutput(accessor, state, result, entity);
    }
}
