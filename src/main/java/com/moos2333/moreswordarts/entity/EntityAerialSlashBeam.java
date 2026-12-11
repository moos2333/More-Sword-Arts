package com.moos2333.moreswordarts.entity;

import dynamicswordskills.util.DamageUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

public class EntityAerialSlashBeam extends EntityThrowable implements IEntityAdditionalSpawnData {
    private float damage;
    private boolean isMagic;
    private int lifespan;
    private float maxRange;
    private double originX;
    private double originY;
    private double originZ;

    public EntityAerialSlashBeam(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
    }

    public EntityAerialSlashBeam(World world, EntityPlayer player, float damage, boolean isMagic, float maxRange, float speed) {
        super(world, player);
        this.damage = damage;
        this.isMagic = isMagic;
        this.maxRange = Math.max(1.0F, maxRange);
        this.originX = player.posX;
        this.originY = player.posY + player.getEyeHeight();
        this.originZ = player.posZ;
        this.lifespan = (int) Math.ceil(this.maxRange / Math.max(0.01F, speed)) + 4;
        this.setSize(0.5F, 0.5F);
    }

    @Override
    public void onUpdate() {
        if (!this.isDead) {
            double dx = this.posX - this.originX;
            double dy = this.posY - this.originY;
            double dz = this.posZ - this.originZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distance >= this.maxRange - 1.0E-3D) {
                this.setDead();
            } else {
                double speed = Math.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
                double remaining = this.maxRange - distance;

                if (speed > remaining) {
                    double scale = remaining / speed;
                    this.motionX *= scale;
                    this.motionY *= scale;
                    this.motionZ *= scale;
                }
            }
        }

        super.onUpdate();

        if (!this.isDead && this.ticksExisted > this.lifespan) {
            this.setDead();
        }
    }

    @Override
    public float getGravityVelocity() {
        return 0.0F;
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (!this.world.isRemote) {
            if (result.entityHit instanceof EntityLivingBase) {
                EntityLivingBase target = (EntityLivingBase) result.entityHit;
                EntityLivingBase thrower = this.getThrower();
                EntityPlayer owner = thrower instanceof EntityPlayer ? (EntityPlayer) thrower : null;

                if (target != owner && owner != null) {
                    target.hurtResistantTime = 0;
                    target.hurtTime = 0;

                    DamageSource source = DamageUtils.causeIndirectComboDamage(this, owner);
                    if (this.isMagic) {
                        source.setMagicDamage().setDamageBypassesArmor();
                    }

                    target.attackEntityFrom(source, this.damage);
                }
            }
            this.setDead();
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setFloat("AerialSlashDamage", this.damage);
        compound.setBoolean("AerialSlashMagic", this.isMagic);
        compound.setInteger("AerialSlashLifespan", this.lifespan);
        compound.setFloat("AerialSlashRange", this.maxRange);
        compound.setDouble("AerialSlashOriginX", this.originX);
        compound.setDouble("AerialSlashOriginY", this.originY);
        compound.setDouble("AerialSlashOriginZ", this.originZ);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.damage = compound.getFloat("AerialSlashDamage");
        this.isMagic = compound.getBoolean("AerialSlashMagic");
        this.lifespan = compound.getInteger("AerialSlashLifespan");
        this.maxRange = compound.getFloat("AerialSlashRange");
        this.originX = compound.getDouble("AerialSlashOriginX");
        this.originY = compound.getDouble("AerialSlashOriginY");
        this.originZ = compound.getDouble("AerialSlashOriginZ");
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeFloat(this.maxRange);
        buffer.writeDouble(this.originX);
        buffer.writeDouble(this.originY);
        buffer.writeDouble(this.originZ);
        buffer.writeInt(this.lifespan);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.maxRange = buffer.readFloat();
        this.originX = buffer.readDouble();
        this.originY = buffer.readDouble();
        this.originZ = buffer.readDouble();
        this.lifespan = buffer.readInt();
    }
}
