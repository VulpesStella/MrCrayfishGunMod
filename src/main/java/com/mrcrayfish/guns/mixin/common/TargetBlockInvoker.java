package com.mrcrayfish.guns.mixin.common;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.TargetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TargetBlock.class)
public interface TargetBlockInvoker
{
    @Invoker("updateRedstoneOutput")
    static int cgm$invokeUpdateRedstoneOutput(LevelAccessor level, BlockState state, BlockHitResult hitResult, Entity entity)
    {
        throw new AssertionError("TargetBlock invoker was not transformed");
    }
}
