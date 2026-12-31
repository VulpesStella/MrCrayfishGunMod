package com.mrcrayfish.guns.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * Author: MrCrayfish
 */
public class AttachmentItem extends Item implements IMeta
{
    /* The weapon being rendered, or null. Set by the client so attachments copy the foil of their weapon */
    public static Supplier<ItemStack> renderingWeapon = () -> null;

    public AttachmentItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack)
    {
        ItemStack weapon = renderingWeapon.get();
        return weapon != null ? weapon.getItem().isFoil(weapon) : super.isFoil(stack);
    }
}
