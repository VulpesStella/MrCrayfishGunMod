package com.mrcrayfish.guns;

import com.mrcrayfish.guns.common.Gun;
import com.mrcrayfish.guns.crafting.WorkbenchIngredient;
import com.mrcrayfish.guns.item.attachment.IAttachment;
import com.mrcrayfish.guns.util.StackData;
import com.mrcrayfish.guns.util.InventoryUtil;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReviewFixTest
{
    @BeforeAll
    static void bootstrap()
    {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void overlappingIngredientsNeverCountTheSameItemTwice()
    {
        WorkbenchIngredient iron = new WorkbenchIngredient(Optional.of(BuiltInRegistries.ITEM.getKey(Items.IRON_INGOT)), Optional.empty(), 1);
        List<WorkbenchIngredient> twice = List.of(iron, iron);
        assertNull(InventoryUtil.planPayment(List.of(new ItemStack(Items.IRON_INGOT, 1)), twice));
        assertArrayEquals(new int[]{1, 1}, InventoryUtil.planPayment(List.of(new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_INGOT)), twice));
        assertArrayEquals(new int[]{2}, InventoryUtil.planPayment(List.of(new ItemStack(Items.IRON_INGOT, 5)), twice));
    }

    @Test
    void attachmentEnchantmentsSurviveTheRoundTrip()
    {
        HolderLookup.Provider registries = VanillaRegistries.createLookup();
        ItemStack stock = new ItemStack(Items.STICK);
        stock.enchant(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.BINDING_CURSE), 1);

        CompoundTag attachments = new CompoundTag();
        attachments.put("Stock", stock.save(registries, new CompoundTag()));
        ItemStack gun = new ItemStack(Items.BOW);
        StackData.update(gun, tag -> tag.put("Attachments", attachments));

        StackData.clientRegistries = () -> registries;
        try
        {
            ItemStack read = Gun.getAttachment(IAttachment.Type.STOCK, gun);
            assertEquals(stock.getEnchantments(), read.getEnchantments());
        }
        finally
        {
            StackData.clientRegistries = () -> null;
        }
    }
}
