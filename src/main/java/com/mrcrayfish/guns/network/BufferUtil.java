package com.mrcrayfish.guns.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

/**
 * Author: MrCrayfish
 */
public class BufferUtil
{
    public static void writeVec3(FriendlyByteBuf buffer, Vec3 vec)
    {
        buffer.writeDouble(vec.x);
        buffer.writeDouble(vec.y);
        buffer.writeDouble(vec.z);
    }

    public static Vec3 readVec3(FriendlyByteBuf buffer)
    {
        return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    /**
     * Writes an ItemStack to a buffer without it's tag compound
     *
     * @param buf   the byte buffer to write to
     * @param stack the item stack to write
     */
    public static void writeItemStackToBufIgnoreTag(ByteBuf buf, ItemStack stack)
    {
        if(stack.isEmpty())
        {
            buf.writeShort(-1);
            return;
        }
        buf.writeShort(Item.getId(stack.getItem()));
        buf.writeByte(stack.getCount());
    }

    /**
     * Reads an ItemStack from a buffer that has no tag compound.
     *
     * @param buf the byte buffer to read from
     * @return the read item stack
     */
    public static ItemStack readItemStackFromBufIgnoreTag(ByteBuf buf)
    {
        int id = buf.readShort();
        if(id < 0)
        {
            return ItemStack.EMPTY;
        }
        return new ItemStack(Item.byId(id), buf.readByte());
    }
}
