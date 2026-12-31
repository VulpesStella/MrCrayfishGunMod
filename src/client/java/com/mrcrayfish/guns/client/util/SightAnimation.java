package com.mrcrayfish.guns.client.util;

import com.google.gson.JsonObject;
import com.mrcrayfish.guns.annotation.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import com.mrcrayfish.guns.util.NbtSerializable;

import java.util.Locale;

/**
 * Author: MrCrayfish
 */
public class SightAnimation implements NbtSerializable<CompoundTag>
{
    public static final SightAnimation DEFAULT = new SightAnimation();

    @Optional
    protected Easings viewportCurve = Easings.LINEAR;

    @Optional
    protected Easings sightCurve = Easings.EASE_OUT_QUAD;

    @Optional
    protected Easings fovCurve = Easings.LINEAR;

    @Optional
    protected Easings aimTransformCurve = Easings.EASE_IN_QUAD;

    public Easings getViewportCurve()
    {
        return this.viewportCurve;
    }

    public Easings getSightCurve()
    {
        return this.sightCurve;
    }

    public Easings getFovCurve()
    {
        return this.fovCurve;
    }

    public Easings getAimTransformCurve()
    {
        return this.aimTransformCurve;
    }

    @Override
    public CompoundTag serializeNBT()
    {
        CompoundTag tag = new CompoundTag();
        tag.putString("ViewportCurve", this.viewportCurve.name().toLowerCase(Locale.ROOT));
        tag.putString("SightCurve", this.sightCurve.name().toLowerCase(Locale.ROOT));
        tag.putString("FovCurve", this.fovCurve.name().toLowerCase(Locale.ROOT));
        tag.putString("AimTransformCurve", this.aimTransformCurve.name().toLowerCase(Locale.ROOT));
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag)
    {
        if(tag.contains("ViewportCurve", Tag.TAG_STRING))
        {
            this.viewportCurve = Easings.byName(tag.getString("ViewportCurve"));
        }
        if(tag.contains("SightCurve", Tag.TAG_STRING))
        {
            this.sightCurve = Easings.byName(tag.getString("SightCurve"));
        }
        if(tag.contains("FovCurve", Tag.TAG_STRING))
        {
            this.fovCurve = Easings.byName(tag.getString("FovCurve"));
        }
        if(tag.contains("AimTransformCurve", Tag.TAG_STRING))
        {
            this.aimTransformCurve = Easings.byName(tag.getString("AimTransformCurve"));
        }
    }

    public JsonObject toJsonObject()
    {
        JsonObject object = new JsonObject();
        if(this.viewportCurve != Easings.LINEAR)
        {
            object.addProperty("viewportCurve", this.viewportCurve.getName());
        }
        if(this.sightCurve != Easings.EASE_OUT_QUAD)
        {
            object.addProperty("sightCurve", this.sightCurve.getName());
        }
        if(this.fovCurve != Easings.LINEAR)
        {
            object.addProperty("fovCurve", this.fovCurve.getName());
        }
        if(this.aimTransformCurve != Easings.EASE_IN_QUAD)
        {
            object.addProperty("aimTransformCurve", this.aimTransformCurve.getName());
        }
        return object;
    }

    public SightAnimation copy()
    {
        SightAnimation sightAnimation = new SightAnimation();
        sightAnimation.viewportCurve = this.viewportCurve;
        sightAnimation.sightCurve = this.sightCurve;
        sightAnimation.fovCurve = this.fovCurve;
        sightAnimation.aimTransformCurve = this.aimTransformCurve;
        return sightAnimation;
    }

    public static Builder builder()
    {
        return new Builder();
    }

    public static class Builder
    {
        private final SightAnimation sightAnimation;

        protected Builder()
        {
            this.sightAnimation = new SightAnimation();
        }

        public Builder setViewportCurve(Easings viewportCurve)
        {
            this.sightAnimation.viewportCurve = viewportCurve;
            return this;
        }

        public Builder setSightCurve(Easings sightCurve)
        {
            this.sightAnimation.sightCurve = sightCurve;
            return this;
        }

        public Builder setFovCurve(Easings fovCurve)
        {
            this.sightAnimation.fovCurve = fovCurve;
            return this;
        }

        public Builder setAimTransformCurve(Easings aimTransformCurve)
        {
            this.sightAnimation.aimTransformCurve = aimTransformCurve;
            return this;
        }

        public SightAnimation build()
        {
            return this.sightAnimation.copy();
        }
    }
}
