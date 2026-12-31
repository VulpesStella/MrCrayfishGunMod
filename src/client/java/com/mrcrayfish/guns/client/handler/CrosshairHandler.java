package com.mrcrayfish.guns.client.handler;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.guns.client.ClientSettings;
import com.mrcrayfish.guns.Reference;
import com.mrcrayfish.guns.client.render.crosshair.Crosshair;
import com.mrcrayfish.guns.client.render.crosshair.TechCrosshair;
import com.mrcrayfish.guns.client.render.crosshair.TexturedCrosshair;
import com.mrcrayfish.guns.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Author: MrCrayfish
 */
public class CrosshairHandler
{
    private static CrosshairHandler instance;

    public static CrosshairHandler get()
    {
        if(instance == null)
        {
            instance = new CrosshairHandler();
        }
        return instance;
    }

    private final Map<ResourceLocation, Crosshair> idToCrosshair = new HashMap<>();
    private final List<Crosshair> registeredCrosshairs = new ArrayList<>();
    private Crosshair currentCrosshair = null;

    private CrosshairHandler()
    {
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "better_default")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "circle")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "filled_circle"), false));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "square")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "round")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "arrow")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "dot")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "box")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "hit_marker")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "line")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "t")));
        this.register(new TexturedCrosshair(ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "smiley")));
        this.register(new TechCrosshair());
    }

    /**
     * Registers a new crosshair. If the crosshair has already been registered, it will be ignored.
     */
    public void register(Crosshair crosshair)
    {
        if(!this.idToCrosshair.containsKey(crosshair.getLocation()))
        {
            this.idToCrosshair.put(crosshair.getLocation(), crosshair);
            this.registeredCrosshairs.add(crosshair);
        }
    }

    /**
     * Sets the crosshair using the given id. The crosshair with the associated id must be registered
     * or the default crosshair will be used.
     *
     * @param id the id of the crosshair
     */
    public void setCrosshair(ResourceLocation id)
    {
        this.currentCrosshair = this.idToCrosshair.getOrDefault(id, Crosshair.DEFAULT);
    }

    /**
     * Gets the current crosshair
     */
    @Nullable
    public Crosshair getCurrentCrosshair()
    {
        if(this.currentCrosshair == null && this.registeredCrosshairs.size() > 0)
        {
            ResourceLocation id = ResourceLocation.tryParse(ClientSettings.crosshair);
            this.currentCrosshair = id != null ? this.idToCrosshair.getOrDefault(id, Crosshair.DEFAULT) : Crosshair.DEFAULT;
        }
        return this.currentCrosshair;
    }

    /**
     * Gets a list of registered crosshairs. Please note that this list is immutable.
     */
    public List<Crosshair> getRegisteredCrosshairs()
    {
        return ImmutableList.copyOf(this.registeredCrosshairs);
    }

    /**
     * @return true if the vanilla crosshair must not render
     */
    public boolean onRenderCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker)
    {
        Crosshair crosshair = this.getCurrentCrosshair();
        if(AimingHandler.get().getNormalisedAdsProgress() > 0.5)
        {
            return true;
        }

        if(crosshair == null || crosshair.isDefault())
        {
            return false;
        }

        Minecraft mc = Minecraft.getInstance();
        if(mc.player == null)
            return false;

        ItemStack heldItem = mc.player.getMainHandItem();
        if(!(heldItem.getItem() instanceof GunItem))
            return false;

        if(!mc.options.getCameraType().isFirstPerson())
            return true;

        if(mc.player.getUseItem().getItem() == Items.SHIELD)
            return true;

        PoseStack stack = graphics.pose();
        stack.pushPose();
        int scaledWidth = mc.getWindow().getGuiScaledWidth();
        int scaledHeight = mc.getWindow().getGuiScaledHeight();
        crosshair.render(mc, stack, scaledWidth, scaledHeight, deltaTracker.getGameTimeDeltaPartialTick(false));
        stack.popPose();
        return true;
    }

    public void onClientTick()
    {
        Crosshair crosshair = this.getCurrentCrosshair();
        if(crosshair == null || crosshair.isDefault())
            return;

        crosshair.tick();
    }

    public void onGunFired()
    {
        Crosshair crosshair = this.getCurrentCrosshair();
        if(crosshair == null || crosshair.isDefault())
            return;

        crosshair.onGunFired();
    }
}
