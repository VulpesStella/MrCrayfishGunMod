package com.mrcrayfish.guns.network;

import com.mrcrayfish.guns.common.network.ServerPlayHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PacketValidationTest
{
    @Test
    void acceptsEveryHotbarSlot()
    {
        for(int slot = 0; slot < 9; slot++)
        {
            assertTrue(ServerPlayHandler.isValidShot(slot, 180F, -90F));
        }
    }

    @Test
    void rejectsOutOfRangeSlots()
    {
        for(int slot : new int[]{-1, 9, 40, Integer.MIN_VALUE, Integer.MAX_VALUE})
        {
            assertFalse(ServerPlayHandler.isValidShot(slot, 0F, 0F), "slot " + slot);
        }
    }

    @Test
    void rejectsNonFiniteRotation()
    {
        for(float bad : new float[]{Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY})
        {
            assertFalse(ServerPlayHandler.isValidShot(0, bad, 0F));
            assertFalse(ServerPlayHandler.isValidShot(0, 0F, bad));
        }
    }
}
