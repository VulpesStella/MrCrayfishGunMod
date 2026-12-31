package com.mrcrayfish.guns;

import com.mrcrayfish.guns.common.ReloadTracker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReloadMathTest
{
    @Test
    void movesOnlyWhatFitsAndExists()
    {
        assertEquals(30, ReloadTracker.reloadStep(0, 30, 30, 64));
        assertEquals(2, ReloadTracker.reloadStep(28, 30, 5, 64));
        assertEquals(7, ReloadTracker.reloadStep(0, 30, 30, 7));
        assertEquals(0, ReloadTracker.reloadStep(30, 30, 5, 64));
        assertEquals(0, ReloadTracker.reloadStep(0, 30, 5, 0));
        assertEquals(0, ReloadTracker.reloadStep(40, 30, 5, 64));
    }
}
