package com.mrcrayfish.guns.common.network;

import com.mrcrayfish.guns.util.StackData;

import com.mrcrayfish.framework.api.network.LevelLocation;
import com.mrcrayfish.guns.CgmFabric;
import com.mrcrayfish.guns.common.Gun;
import com.mrcrayfish.guns.common.ProjectileManager;
import com.mrcrayfish.guns.common.ShootTracker;
import com.mrcrayfish.guns.common.SpreadTracker;
import com.mrcrayfish.guns.entity.ProjectileEntity;
import com.mrcrayfish.guns.event.GunFireEvent;
import com.mrcrayfish.guns.init.ModEnchantments;
import com.mrcrayfish.guns.init.ModSyncedDataKeys;
import com.mrcrayfish.guns.interfaces.IProjectileFactory;
import com.mrcrayfish.guns.item.GunItem;
import com.mrcrayfish.guns.network.PacketHandler;
import com.mrcrayfish.guns.network.message.C2SMessageShoot;
import com.mrcrayfish.guns.network.message.S2CMessageBulletTrail;
import com.mrcrayfish.guns.network.message.S2CMessageGunSound;
import com.mrcrayfish.guns.util.GunEnchantmentHelper;
import com.mrcrayfish.guns.util.GunModifierHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.Predicate;

/**
 * Author: MrCrayfish
 */
public class ServerPlayHandler
{

    private static final Predicate<LivingEntity> HOSTILE_ENTITIES = entity -> entity.getSoundSource() == SoundSource.HOSTILE && !(entity instanceof NeutralMob);

    public static boolean hasValidSlot(ServerPlayer player)
    {
        return Inventory.isHotbarSlot(player.getInventory().selected);
    }

    /**
     * The shoot packet carries no slot, so the slot is the one the server has selected for the player.
     */
    public static boolean isValidShot(int slot, float yaw, float pitch)
    {
        return Inventory.isHotbarSlot(slot) && Float.isFinite(yaw) && Float.isFinite(pitch);
    }

    /**
     * Fires the weapon the player is currently holding.
     * This is only intended for use on the logical server.
     *
     * @param player the player for who's weapon to fire
     */
    public static void handleShoot(C2SMessageShoot message, ServerPlayer player)
    {
        if(player.isSpectator())
            return;

        if(!isValidShot(player.getInventory().selected, message.getRotationYaw(), message.getRotationPitch()))
            return;

        if(player.getUseItem().getItem() == Items.SHIELD)
            return;

        Level world = player.level();
        ItemStack heldItem = player.getItemInHand(InteractionHand.MAIN_HAND);
        if(heldItem.getItem() instanceof GunItem item && (Gun.hasAmmo(heldItem) || player.isCreative()))
        {
            Gun modifiedGun = item.getModifiedGun(heldItem);
            if(modifiedGun != null)
            {
                IProjectileFactory factory = ProjectileManager.getInstance().getFactory(modifiedGun.getProjectile().getItem());

                if(!GunFireEvent.PRE.invoker().allowFire(player, heldItem))
                    return;

                /* Updates the yaw and pitch with the clients current yaw and pitch */
                player.setYRot(Mth.wrapDegrees(message.getRotationYaw()));
                player.setXRot(Mth.clamp(message.getRotationPitch(), -90F, 90F));

                ShootTracker tracker = ShootTracker.getShootTracker(player);
                if(tracker.hasCooldown(item) && tracker.getRemaining(item) > com.mrcrayfish.guns.Config.get().gameplay.cooldownThreshold)
                {
                    CgmFabric.LOGGER.warn(player.getName().getString() + "(" + player.getUUID() + ") tried to fire before cooldown finished or server is lagging? Remaining milliseconds: " + tracker.getRemaining(item));
                    return;
                }
                tracker.putCooldown(heldItem, item, modifiedGun);

                if(ModSyncedDataKeys.RELOADING.getValue(player))
                {
                    ModSyncedDataKeys.RELOADING.setValue(player, false);
                }

                if(!modifiedGun.getGeneral().isAlwaysSpread() && modifiedGun.getGeneral().getSpread() > 0.0F)
                {
                    SpreadTracker.get(player).update(player, item);
                }

                int count = modifiedGun.getGeneral().getProjectileAmount();
                Gun.Projectile projectileProps = modifiedGun.getProjectile();
                ProjectileEntity[] spawnedProjectiles = new ProjectileEntity[count];
                for(int i = 0; i < count; i++)
                {
                    ProjectileEntity projectileEntity = factory.create(world, player, heldItem, item, modifiedGun);
                    projectileEntity.setWeapon(heldItem);
                    projectileEntity.setAdditionalDamage(Gun.getAdditionalDamage(heldItem));
                    world.addFreshEntity(projectileEntity);
                    spawnedProjectiles[i] = projectileEntity;
                    projectileEntity.tick();
                }
                if(!projectileProps.isVisible())
                {
                    double spawnX = player.getX();
                    double spawnY = player.getY() + 1.0;
                    double spawnZ = player.getZ();
                    double radius = com.mrcrayfish.guns.Config.get().gameplay.projectileTrackingRange;
                    ParticleOptions data = GunEnchantmentHelper.getParticle(heldItem);
                    S2CMessageBulletTrail messageBulletTrail = new S2CMessageBulletTrail(spawnedProjectiles, projectileProps, player.getId(), data);
                    PacketHandler.getPlayChannel().sendToNearbyPlayers(() -> LevelLocation.create((ServerLevel) player.level(), spawnX, spawnY, spawnZ, radius), messageBulletTrail);
                }

                player.level().gameEvent(GameEvent.PROJECTILE_SHOOT, player.position(), GameEvent.Context.of(player));

                GunFireEvent.POST.invoker().onFire(player, heldItem);

                if(com.mrcrayfish.guns.Config.get().aggroMobs.enabled)
                {
                    double radius = GunModifierHelper.getModifiedFireSoundRadius(heldItem, com.mrcrayfish.guns.Config.get().aggroMobs.unsilencedRange);
                    double x = player.getX();
                    double y = player.getY() + 0.5;
                    double z = player.getZ();
                    AABB box = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
                    radius *= radius;
                    double dx, dy, dz;
                    for(LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, box, HOSTILE_ENTITIES))
                    {
                        dx = x - entity.getX();
                        dy = y - entity.getY();
                        dz = z - entity.getZ();
                        if(dx * dx + dy * dy + dz * dz <= radius)
                        {
                            entity.setLastHurtByMob(com.mrcrayfish.guns.Config.get().aggroMobs.angerHostileMobs ? player : entity);
                        }
                    }
                }

                ResourceLocation fireSound = getFireSound(heldItem, modifiedGun);
                if(fireSound != null)
                {
                    double posX = player.getX();
                    double posY = player.getY() + player.getEyeHeight();
                    double posZ = player.getZ();
                    float volume = GunModifierHelper.getFireSoundVolume(heldItem);
                    float pitch = 0.9F + world.random.nextFloat() * 0.2F;
                    double radius = GunModifierHelper.getModifiedFireSoundRadius(heldItem, com.mrcrayfish.guns.Config.get().gameplay.gunShotMaxDistance);
                    boolean muzzle = modifiedGun.getDisplay().getFlash() != null;
                    S2CMessageGunSound messageSound = new S2CMessageGunSound(fireSound, SoundSource.PLAYERS, (float) posX, (float) posY, (float) posZ, volume, pitch, player.getId(), muzzle, false);
                    PacketHandler.getPlayChannel().sendToNearbyPlayers(() -> LevelLocation.create((ServerLevel) player.level(), posX, posY, posZ, radius), messageSound);
                }

                if(!player.isCreative())
                {
                    CompoundTag tag = StackData.get(heldItem);
                    if(tag == null || !tag.getBoolean("IgnoreAmmo"))
                    {
                        int level = GunEnchantmentHelper.getLevel(heldItem, ModEnchantments.RECLAIMED);
                        if(level == 0 || player.level().random.nextInt(4 - Mth.clamp(level, 1, 2)) != 0)
                        {
                            StackData.update(heldItem, data -> data.putInt("AmmoCount", Math.max(0, data.getInt("AmmoCount") - 1)));
                        }
                    }
                }

                player.awardStat(Stats.ITEM_USED.get(item));
            }
        }
        else
        {
            world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.8F);
        }
    }

    private static ResourceLocation getFireSound(ItemStack stack, Gun modifiedGun)
    {
        ResourceLocation fireSound = null;
        if(GunModifierHelper.isSilencedFire(stack))
        {
            fireSound = modifiedGun.getSounds().getSilencedFire();
        }
        else if(stack.isEnchanted())
        {
            fireSound = modifiedGun.getSounds().getEnchantedFire();
        }
        if(fireSound != null)
        {
            return fireSound;
        }
        return modifiedGun.getSounds().getFire();
    }

    /**
     * Crafts the specified item at the workstation the player is currently using.
     * This is only intended for use on the logical server.
     *
     * @param player the player who is crafting
     * @param id     the id of an item which is registered as a valid workstation recipe
     * @param pos    the block position of the workstation the player is using
     */
    public static boolean canCraft(boolean rightMenu, boolean samePos, boolean stillValid, boolean hasRecipe, boolean hasMaterials)
    {
        return rightMenu && samePos && stillValid && hasRecipe && hasMaterials;
    }

    /**
     * Server side of the craft button.
     */
    public static void handleCraft(ServerPlayer player, ResourceLocation id, BlockPos pos)
    {
        if(!(player.containerMenu instanceof com.mrcrayfish.guns.common.container.WorkbenchContainer workbench))
            return;
        Level level = player.level();
        com.mrcrayfish.guns.crafting.WorkbenchRecipe recipe = com.mrcrayfish.guns.crafting.WorkbenchRecipes.getRecipeById(level, id);
        if(!canCraft(true, workbench.getPos().equals(pos), workbench.stillValid(player), recipe != null, recipe != null && recipe.hasMaterials(player)))
            return;

        recipe.consumeMaterials(player);
        ItemStack result = recipe.getItem();
        ItemStack dye = workbench.getWorkbench().getInventory().get(0);
        if(dye.getItem() instanceof net.minecraft.world.item.DyeItem dyeItem && result.getItem() instanceof com.mrcrayfish.guns.item.IColored colored && colored.canColor(result))
        {
            colored.setColor(result, dyeItem.getDyeColor().getTextureDiffuseColor() & 0xFFFFFF);
            workbench.getWorkbench().removeItem(0, 1);
        }
        level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.125, pos.getZ() + 0.5, result));
    }

    /**
     * @param player
     */
    public static void handleUnload(ServerPlayer player)
    {
        if(!hasValidSlot(player))
            return;

        ItemStack stack = player.getMainHandItem();
        if(stack.getItem() instanceof GunItem)
        {
            CompoundTag tag = StackData.get(stack);
            if(tag != null && tag.contains("AmmoCount", Tag.TAG_INT))
            {
                int count = tag.getInt("AmmoCount");

                GunItem gunItem = (GunItem) stack.getItem();
                Gun gun = gunItem.getModifiedGun(stack);
                ResourceLocation id = gun.getProjectile().getItem();

                Item item = BuiltInRegistries.ITEM.get(id);
                if(item == Items.AIR)
                {
                    return;
                }
                StackData.update(stack, data -> data.putInt("AmmoCount", 0));

                int maxStackSize = new ItemStack(item).getMaxStackSize();
                int stacks = count / maxStackSize;
                for(int i = 0; i < stacks; i++)
                {
                    spawnAmmo(player, new ItemStack(item, maxStackSize));
                }

                int remaining = count % maxStackSize;
                if(remaining > 0)
                {
                    spawnAmmo(player, new ItemStack(item, remaining));
                }
            }
        }
    }

    /**
     * @param player
     * @param stack
     */
    private static void spawnAmmo(ServerPlayer player, ItemStack stack)
    {
        player.getInventory().add(stack);
        if(stack.getCount() > 0)
        {
            Level playerLevel = player.level();
            playerLevel.addFreshEntity(new ItemEntity(playerLevel, player.getX(), player.getY(), player.getZ(), stack.copy()));
        }
    }

    /**
     * @param player
     */
    /**
     * Recolours the held weapon or one of its attachments from the attachments screen. A colour costs one matching dye
     * (free in creative); removing it is free.
     */
    public static void handleDye(ServerPlayer player, int piece, int dye)
    {
        if(!(player.containerMenu instanceof com.mrcrayfish.guns.common.container.AttachmentContainer) || !hasValidSlot(player))
            return;

        if(piece < -1 || piece >= com.mrcrayfish.guns.item.attachment.IAttachment.Type.values().length)
            return;

        net.minecraft.world.inventory.Slot slot = piece == -1 ? null : player.containerMenu.getSlot(piece);
        ItemStack stack = slot == null ? player.getMainHandItem() : slot.getItem().copy();
        if(!(stack.getItem() instanceof com.mrcrayfish.guns.item.IColored colored) || !colored.canColor(stack))
            return;

        if(dye == -1)
        {
            colored.removeColor(stack);
            if(slot != null)
                slot.set(stack);
            return;
        }

        if(dye < 0 || dye > 15)
            return;

        net.minecraft.world.item.DyeColor color = net.minecraft.world.item.DyeColor.byId(dye);
        int value = color.getTextureDiffuseColor() & 0xFFFFFF;
        if(colored.hasColor(stack) && (colored.getColor(stack) & 0xFFFFFF) == value)
            return;

        if(!player.isCreative())
        {
            net.minecraft.world.item.Item item = net.minecraft.world.item.DyeItem.byColor(color);
            if(player.getInventory().clearOrCountMatchingItems(s -> s.is(item), 1, player.inventoryMenu.getCraftSlots()) == 0)
                return;
        }
        colored.setColor(stack, value);
        if(slot != null)
            slot.set(stack);
    }

    public static void handleAttachments(ServerPlayer player)
    {
        ItemStack heldItem = player.getMainHandItem();
        if(hasValidSlot(player) && heldItem.getItem() instanceof GunItem)
        {
            player.openMenu(new net.minecraft.world.SimpleMenuProvider((windowId, inventory, p) -> new com.mrcrayfish.guns.common.container.AttachmentContainer(windowId, inventory, heldItem), net.minecraft.network.chat.Component.translatable("container.cgm.attachments")));
        }
    }
}
