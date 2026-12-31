package com.mrcrayfish.guns;

import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.MixinEnvironment;

/** Mixins only apply when their target loads, so a clean boot does not prove them: force every one. */
class MixinAuditTest
{
    @Test
    void everyMixinApplies()
    {
        MixinEnvironment.getCurrentEnvironment().audit();
    }
}
