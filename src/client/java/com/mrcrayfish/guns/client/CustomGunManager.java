package com.mrcrayfish.guns.client;

import com.mrcrayfish.guns.common.CustomGun;
import com.mrcrayfish.guns.init.ModItems;
import com.mrcrayfish.guns.network.message.S2CMessageUpdateGuns;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import com.mrcrayfish.guns.util.StackData;

/**
 * Author: MrCrayfish
 */
public class CustomGunManager
{
    private static Map<ResourceLocation, CustomGun> customGunMap;

    public static boolean updateCustomGuns(S2CMessageUpdateGuns message)
    {
        return updateCustomGuns(message.getCustomGuns());
    }

    private static boolean updateCustomGuns(Map<ResourceLocation, CustomGun> customGunMap)
    {
        CustomGunManager.customGunMap = customGunMap;
        return true;
    }

    public static void fill(CreativeModeTab.Output output, HolderLookup.Provider provider)
    {
        if(customGunMap != null)
        {
            customGunMap.forEach((id, gun) ->
            {
                ItemStack stack = new ItemStack(ModItems.PISTOL);
                stack.set(DataComponents.CUSTOM_NAME, Component.translatable("item." + id.getNamespace() + "." + id.getPath() + ".name"));
                StackData.update(stack, tag -> {
                    tag.put("Model", gun.getModel().save(provider, new CompoundTag()));
                    tag.put("Gun", gun.getGun().serializeNBT());
                    tag.putBoolean("Custom", true);
                    tag.putInt("AmmoCount", gun.getGun().getGeneral().getMaxAmmo());
                });
                output.accept(stack);
            });
        }
    }

    public static void onDisconnect()
    {
        customGunMap = null;
    }

}
