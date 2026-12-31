package com.mrcrayfish.guns;

import com.mrcrayfish.guns.common.network.ServerPlayHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CraftGuardTest
{
    @Test
    void everyCheckIsRequired()
    {
        assertTrue(ServerPlayHandler.canCraft(true, true, true, true, true));
        for(int i = 0; i < 5; i++)
        {
            boolean[] a = {true, true, true, true, true};
            a[i] = false;
            assertFalse(ServerPlayHandler.canCraft(a[0], a[1], a[2], a[3], a[4]), "check " + i);
        }
    }
}
