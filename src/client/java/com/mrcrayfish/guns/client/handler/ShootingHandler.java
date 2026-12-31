package com.mrcrayfish.guns.client.handler;

import com.mrcrayfish.guns.client.KeyBinds;
import com.mrcrayfish.guns.common.GripType;
import com.mrcrayfish.guns.common.Gun;
import com.mrcrayfish.guns.event.GunFireEvent;
import com.mrcrayfish.guns.item.GunItem;
import com.mrcrayfish.guns.network.PacketHandler;
import com.mrcrayfish.guns.network.message.C2SMessageShoot;
import com.mrcrayfish.guns.network.message.C2SMessageShooting;
import com.mrcrayfish.guns.util.GunEnchantmentHelper;
import com.mrcrayfish.guns.util.GunModifierHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Author: MrCrayfish
 */
public class ShootingHandler
{
    private static ShootingHandler instance;

    public static ShootingHandler get()
    {
        if(instance == null)
        {
            instance = new ShootingHandler();
        }
        return instance;
    }

    private boolean shooting;

    private ShootingHandler() {}

    private boolean isInGame()
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.getOverlay() != null)
            return false;
        if(mc.screen != null)
            return false;
        if(!mc.mouseHandler.isMouseGrabbed())
            return false;
        return mc.isWindowActive();
    }

    /**
     * Fires the held gun on an attack click.
     * shortcut: flipControls is ignored here, swap attack and use when Config is ported.
     *
     * @return true if vanilla must not attack or mine
     */
    public boolean onAttack(Player player, int clickCount)
    {
        ItemStack heldItem = player.getMainHandItem();
        if(!(heldItem.getItem() instanceof GunItem gunItem))
            return false;

        if(clickCount > 0 && !player.isUsingItem())
        {
            this.fire(player, heldItem);
            if(!gunItem.getModifiedGun(heldItem).getGeneral().isAuto())
            {
                KeyBinds.getShootMapping().setDown(false);
            }
        }
        return true;
    }

    /**
     * @return true if vanilla must not use the item in the given hand
     */
    public boolean shouldCancelUse(Player player, InteractionHand hand)
    {
        ItemStack heldItem = player.getMainHandItem();
        if(!(heldItem.getItem() instanceof GunItem gunItem))
            return false;

        if(hand == InteractionHand.OFF_HAND)
        {
            // Allow shields to be used if weapon is one-handed
            return player.getOffhandItem().getItem() != Items.SHIELD || gunItem.getModifiedGun(heldItem).getGeneral().getGripType() != GripType.ONE_HANDED;
        }
        return AimingHandler.get().isZooming() && AimingHandler.get().isLookingAtInteractableBlock();
    }

    public void onHandleShooting()
    {
        if(!this.isInGame())
            return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if(player != null)
        {
            ItemStack heldItem = player.getMainHandItem();
            if(heldItem.getItem() instanceof GunItem && (Gun.hasAmmo(heldItem) || player.isCreative()))
            {
                boolean shooting = KeyBinds.getShootMapping().isDown();
                if(shooting)
                {
                    if(!this.shooting)
                    {
                        this.shooting = true;
                        PacketHandler.getPlayChannel().sendToServer(new C2SMessageShooting(true));
                    }
                }
                else if(this.shooting)
                {
                    this.shooting = false;
                    PacketHandler.getPlayChannel().sendToServer(new C2SMessageShooting(false));
                }
            }
            else if(this.shooting)
            {
                this.shooting = false;
                PacketHandler.getPlayChannel().sendToServer(new C2SMessageShooting(false));
            }
        }
        else
        {
            this.shooting = false;
        }
    }

    public void onPostClientTick()
    {
        if(!isInGame())
            return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if(player != null)
        {
            ItemStack heldItem = player.getMainHandItem();
            if(heldItem.getItem() instanceof GunItem)
            {
                if(KeyBinds.getShootMapping().isDown())
                {
                    Gun gun = ((GunItem) heldItem.getItem()).getModifiedGun(heldItem);
                    if(gun.getGeneral().isAuto())
                    {
                        this.fire(player, heldItem);
                    }
                }
            }
        }
    }

    public void fire(Player player, ItemStack heldItem)
    {
        if(!(heldItem.getItem() instanceof GunItem))
            return;

        if(!Gun.hasAmmo(heldItem) && !player.isCreative())
            return;
        
        if(player.isSpectator())
            return;

        if(player.getUseItem().getItem() == Items.SHIELD)
            return;

        ItemCooldowns tracker = player.getCooldowns();
        if(!tracker.isOnCooldown(heldItem.getItem()))
        {
            GunItem gunItem = (GunItem) heldItem.getItem();
            Gun modifiedGun = gunItem.getModifiedGun(heldItem);

            if(!GunFireEvent.PRE.invoker().allowFire(player, heldItem))
                return;

            int rate = GunEnchantmentHelper.getRate(heldItem, modifiedGun);
            rate = GunModifierHelper.getModifiedRate(heldItem, rate);
            tracker.addCooldown(heldItem.getItem(), rate);
            PacketHandler.getPlayChannel().sendToServer(new C2SMessageShoot(player));

            GunFireEvent.POST.invoker().onFire(player, heldItem);
        }
    }
}
