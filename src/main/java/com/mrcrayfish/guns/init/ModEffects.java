package com.mrcrayfish.guns.init;

import com.mrcrayfish.guns.Reference;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public class ModEffects
{
    // Neither milk nor a totem removes these, see removeCurableEffects
    public static final Holder<MobEffect> BLINDED = register("blinded");
    public static final Holder<MobEffect> DEAFENED = register("deafened");

    private static Holder<MobEffect> register(String id)
    {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, id), new MobEffect(MobEffectCategory.HARMFUL, 0) {});
    }

    /**
     * Replaces LivingEntity#removeAllEffects for milk and totems. Commands still clear everything.
     */
    public static boolean removeCurableEffects(LivingEntity entity)
    {
        boolean removed = false;
        for(MobEffectInstance instance : List.copyOf(entity.getActiveEffects()))
        {
            if(!instance.is(BLINDED) && !instance.is(DEAFENED))
            {
                removed |= entity.removeEffect(instance.getEffect());
            }
        }
        return removed;
    }

    public static void register() {}
}
