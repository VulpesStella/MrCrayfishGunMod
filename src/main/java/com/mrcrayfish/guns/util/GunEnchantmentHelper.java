package com.mrcrayfish.guns.util;

import com.mrcrayfish.guns.common.Gun;
import com.mrcrayfish.guns.init.ModEnchantments;
import com.mrcrayfish.guns.particles.TrailData;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Author: MrCrayfish
 */
public class GunEnchantmentHelper
{
    public static ParticleOptions getParticle(ItemStack weapon)
    {
        if(getLevel(weapon, ModEnchantments.FIRE_STARTER) > 0)
        {
            return ParticleTypes.LAVA;
        }
        else if(getLevel(weapon, ModEnchantments.PUNCTURING) > 0)
        {
            return ParticleTypes.ENCHANTED_HIT;
        }
        return new TrailData(weapon.isEnchanted());
    }

    public static int getReloadInterval(ItemStack weapon)
    {
        int interval = 10;
        int level = getLevel(weapon, ModEnchantments.QUICK_HANDS);
        if(level > 0)
        {
            interval -= 3 * level;
        }
        return Math.max(interval, 1);
    }

    public static int getRate(ItemStack weapon, Gun modifiedGun)
    {
        int rate = modifiedGun.getGeneral().getRate();
        int level = getLevel(weapon, ModEnchantments.TRIGGER_FINGER);
        if(level > 0)
        {
            float newRate = rate * (0.25F * level);
            rate -= Mth.clamp(newRate, 0, rate);
        }
        return rate;
    }

    public static double getAimDownSightSpeed(ItemStack weapon)
    {
        int level = getLevel(weapon, ModEnchantments.LIGHTWEIGHT);
        return level > 0 ? 1.5 : 1.0;
    }

    public static int getAmmoCapacity(ItemStack weapon, Gun modifiedGun)
    {
        int capacity = modifiedGun.getGeneral().getMaxAmmo();
        int level = getLevel(weapon, ModEnchantments.OVER_CAPACITY);
        if(level > 0)
        {
            capacity += Math.max(level, (capacity / 2) * level);
        }
        return capacity;
    }

    public static double getProjectileSpeedModifier(ItemStack weapon)
    {
        int level = getLevel(weapon, ModEnchantments.ACCELERATOR);
        if(level > 0)
        {
            return 1.0 + 0.5 * level;
        }
        return 1.0;
    }

    public static float getAcceleratorDamage(ItemStack weapon, float damage)
    {
        int level = getLevel(weapon, ModEnchantments.ACCELERATOR);
        if(level > 0)
        {
            return damage + damage * (0.1F * level);
        }
        return damage;
    }

    public static float getPuncturingChance(ItemStack weapon)
    {
        int level = getLevel(weapon, ModEnchantments.PUNCTURING);
        return level * 0.05F;
    }

    public static int getLevel(ItemStack stack, ResourceKey<Enchantment> key)
    {
        return stack.getEnchantments().entrySet().stream()
                .filter(entry -> entry.getKey().is(key))
                .mapToInt(entry -> entry.getIntValue())
                .findFirst()
                .orElse(0);
    }
}
