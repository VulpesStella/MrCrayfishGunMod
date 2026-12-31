package com.mrcrayfish.guns.util;

import java.util.List;
import com.mrcrayfish.guns.crafting.WorkbenchIngredient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Author: MrCrayfish
 */
public class InventoryUtil
{
    public static int getItemStackAmount(Player player, ItemStack find)
    {
        int count = 0;
        for(ItemStack stack : player.getInventory().items)
        {
            if(!stack.isEmpty() && areItemStacksEqualIgnoreCount(stack, find))
            {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static boolean removeItemStack(Player player, ItemStack find)
    {
        int amount = find.getCount();
        for(int i = 0; i < player.getInventory().getContainerSize(); i++)
        {
            ItemStack stack = player.getInventory().getItem(i);
            if(!stack.isEmpty() && areItemStacksEqualIgnoreCount(stack, find))
            {
                if(amount - stack.getCount() < 0)
                {
                    stack.shrink(amount);
                    return true;
                }
                else
                {
                    amount -= stack.getCount();
                    player.getInventory().items.set(i, ItemStack.EMPTY);
                    if(amount == 0)
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean areItemStacksEqualIgnoreCount(ItemStack source, ItemStack target)
    {
        if(source.getItem() != target.getItem())
        {
            return false;
        }
        else if(source.getDamageValue() != target.getDamageValue())
        {
            return false;
        }
        return ItemStack.isSameItemSameComponents(source, target);
    }

    public static boolean hasWorkstationIngredient(Player player, WorkbenchIngredient find)
    {
        int count = 0;
        for(ItemStack stack : player.getInventory().items)
        {
            if(!stack.isEmpty() && find.test(stack))
            {
                count += stack.getCount();
            }
        }
        return find.getCount() <= count;
    }

    /**
     * How much to take from each slot to pay every ingredient, or null if the items cannot cover
     * them all. Ingredients that overlap never count the same item twice.
     */
    public static int[] planPayment(List<ItemStack> items, List<WorkbenchIngredient> materials)
    {
        int[] take = new int[items.size()];
        for(WorkbenchIngredient material : materials)
        {
            int amount = material.getCount();
            for(int i = 0; i < items.size() && amount > 0; i++)
            {
                ItemStack stack = items.get(i);
                if(!stack.isEmpty() && material.test(stack))
                {
                    int used = Math.min(amount, stack.getCount() - take[i]);
                    take[i] += used;
                    amount -= used;
                }
            }
            if(amount > 0)
                return null;
        }
        return take;
    }
}
