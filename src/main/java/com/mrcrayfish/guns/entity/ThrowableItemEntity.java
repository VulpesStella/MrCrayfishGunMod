package com.mrcrayfish.guns.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Author: MrCrayfish
 */
public abstract class ThrowableItemEntity extends ThrowableProjectile implements ISpawnData
{

    private ItemStack item = ItemStack.EMPTY;
    private boolean shouldBounce;
    private float gravityVelocity = 0.03F;

    /* The max life of the entity. If -1, will stay alive forever and will need to be explicitly removed. */
    private int maxLife = 20 * 10;

    public ThrowableItemEntity(EntityType<? extends ThrowableItemEntity> entityType, Level worldIn)
    {
        super(entityType, worldIn);
    }

    public ThrowableItemEntity(EntityType<? extends ThrowableItemEntity> entityType, Level world, LivingEntity player)
    {
        super(entityType, player, world);
    }

    public ThrowableItemEntity(EntityType<? extends ThrowableItemEntity> entityType, Level world, double x, double y, double z)
    {
        super(entityType, x, y, z, world);
    }

    public void setItem(ItemStack item)
    {
        this.item = item;
    }

    public ItemStack getItem()
    {
        return this.item;
    }

    protected void setShouldBounce(boolean shouldBounce)
    {
        this.shouldBounce = shouldBounce;
    }

    protected void setGravityVelocity(float gravity)
    {
        this.gravityVelocity = gravity;
    }

    @Override
    protected double getDefaultGravity()
    {
        return this.gravityVelocity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    public void setMaxLife(int maxLife)
    {
        this.maxLife = maxLife;
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.shouldBounce && this.tickCount >= this.maxLife)
        {
            this.remove(RemovalReason.KILLED);
            this.onDeath();
            return;
        }

        if (com.mrcrayfish.guns.Config.get().gameplay.projectileSlowDownInFluids && (this.isInWater() || this.isInLava())) {
            Vec3 delta = this.getDeltaMovement();
            double dx = delta.x;
            double dy = delta.y;
            double dz = delta.z;
            double x1 = this.getX() + dx;
            double y1 = this.getY() + dy;
            double z1 = this.getZ() + dz;

            for(int j = 0; j < 4; ++j) {
                this.level().addParticle(ParticleTypes.BUBBLE, x1 - dx * 0.25D, y1 - dy * 0.25D, z1 - dz * 0.25D, dx, dy, dz);
            }
            this.setDeltaMovement(delta.scale(.5F));
        }
    }

    public void onDeath() {}

    @Override
    public void addAdditionalSaveData(CompoundTag tag)
    {
        super.addAdditionalSaveData(tag);
        if(!this.item.isEmpty())
            tag.put("GrenadeItem", this.item.save(this.registryAccess()));
        tag.putBoolean("ShouldBounce", this.shouldBounce);
        tag.putFloat("GravityVelocity", this.gravityVelocity);
        // tickCount restarts at 0 on load, so store what is left of the fuse
        tag.putInt("MaxLife", this.maxLife - this.tickCount);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag)
    {
        super.readAdditionalSaveData(tag);
        if(!tag.contains("MaxLife"))
            return;
        this.item = ItemStack.parseOptional(this.registryAccess(), tag.getCompound("GrenadeItem"));
        this.shouldBounce = tag.getBoolean("ShouldBounce");
        this.gravityVelocity = tag.getFloat("GravityVelocity");
        this.maxLife = tag.getInt("MaxLife");
    }

    @Override
    protected void onHit(HitResult result)
    {
        switch(result.getType())
        {
            case BLOCK:
                BlockHitResult blockResult = (BlockHitResult) result;
                if(this.shouldBounce)
                {
                    BlockPos resultPos = blockResult.getBlockPos();
                    BlockState state = this.level().getBlockState(resultPos);
                    SoundEvent event = state.getSoundType().getStepSound();
                    double speed = this.getDeltaMovement().length();
                    if(speed > 0.1)
                    {
                        this.level().playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z, event, SoundSource.AMBIENT, 1.0F, 1.0F);
                        this.level().gameEvent(GameEvent.PROJECTILE_LAND, position(), GameEvent.Context.of(this));
                    }
                    this.bounce(blockResult.getDirection());
                }
                else
                {
                    this.remove(RemovalReason.KILLED);
                    this.onDeath();
                }
                break;
            case ENTITY:
                EntityHitResult entityResult = (EntityHitResult) result;
                Entity entity = entityResult.getEntity();
                if(this.shouldBounce)
                {
                    double speed = this.getDeltaMovement().length();
                    if(speed > 0.1)
                    {
                        entity.hurt(entity.damageSources().thrown(this, this.getOwner()), 1.0F);
                    }
                    this.bounce(Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite());
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.25, 1.0, 0.25));
                }
                else
                {
                    this.remove(RemovalReason.KILLED);
                    this.onDeath();
                }
                break;
            default:
                break;
        }
    }

    private void bounce(Direction direction)
    {
        switch(direction.getAxis())
        {
            case X:
                this.setDeltaMovement(this.getDeltaMovement().multiply(-0.5, 0.75, 0.75));
                break;
            case Y:
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.75, -0.25, 0.75));
                if(this.getDeltaMovement().y() < this.getGravity())
                {
                    this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0, 1));
                }
                break;
            case Z:
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.75, 0.75, -0.5));
                break;
        }
    }

    @Override
    public boolean isNoGravity()
    {
        return false;
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer)
    {
        buffer.writeBoolean(this.shouldBounce);
        buffer.writeFloat(this.gravityVelocity);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.item);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer)
    {
        this.shouldBounce = buffer.readBoolean();
        this.gravityVelocity = buffer.readFloat();
        this.item = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
    }

}
