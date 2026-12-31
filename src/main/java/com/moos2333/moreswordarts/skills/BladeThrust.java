package com.moos2333.moreswordarts.skills;

import com.moos2333.moreswordarts.config.BladeThrustConfig;
import dynamicswordskills.api.SkillGroup;
import dynamicswordskills.entity.DSSPlayerInfo;
import dynamicswordskills.ref.ModSounds;
import dynamicswordskills.skills.ILockOnTarget;
import dynamicswordskills.skills.SkillActive;
import dynamicswordskills.skills.Skills;
import dynamicswordskills.util.DamageUtils;
import dynamicswordskills.util.PlayerUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class BladeThrust extends SkillActive {

    private static final double BASE_MOVE_SPEED = 0.1D;

    private static final int IDLE = 0;
    private static final int WINDUP = 1;
    private static final int DASHING = 2;
    private static final int SECOND_WINDUP = 3;
    private static final int SECOND_DASHING = 4;
    private static final int RECOVERY = 5;

    private static final float STRIKE_POSE = 0.5F;
    private static final float WINDUP_PEAK_POSE = 0.2F;

    private Entity target;
    private Vec3d trajectory;
    private int phase = IDLE;
    private int phaseTimer;
    private boolean firstHit;
    private boolean secondHit;
    private boolean dual;

    public BladeThrust(String translationKey) {
        super(translationKey);
        this.addDefaultTooltip();
    }

    private BladeThrust(BladeThrust skill) {
        super(skill);
    }

    @Override
    public BladeThrust newInstance() {
        return new BladeThrust(this);
    }

    @Override
    public byte getMaxLevel() {
        return 10;
    }

    @Override
    public boolean displayInGroup(SkillGroup group) {
        return super.displayInGroup(group) || group == Skills.SWORD_GROUP || group == Skills.TARGETED_GROUP;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean showIconIfUnknown(EntityPlayer player) {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(List<String> desc, EntityPlayer player) {
        float first = (BladeThrustConfig.baseMultiplier + BladeThrustConfig.maxSpeedMultiplierBonus) * this.level;
        float second = (BladeThrustConfig.secondBaseMultiplier + BladeThrustConfig.secondMaxSpeedMultiplierBonus) * this.level;
        desc.add(new TextComponentTranslation(this.getTranslationKey() + ".info.damage", String.valueOf((int)(first * 100.0F)), String.valueOf((int)BladeThrustConfig.maxFlatDamage)).getUnformattedText());
        desc.add(new TextComponentTranslation(this.getTranslationKey() + ".info.dual", String.valueOf((int)(second * 100.0F))).getUnformattedText());
        desc.add(new TextComponentTranslation(this.getTranslationKey() + ".info.speed").getUnformattedText());
        desc.add(new TextComponentTranslation(this.getTranslationKey() + ".info.flat").getUnformattedText());
        desc.add(this.getExhaustionDisplay(this.getExhaustion()));
    }

    @Override
    public boolean isActive() {
        return this.phase != IDLE;
    }

    @Override
    protected float getExhaustion() {
        return Math.max(1.0F, BladeThrustConfig.exhaustion - 0.2F * this.level);
    }

    private static Entity getLockedTarget(EntityPlayer player) {
        DSSPlayerInfo info = DSSPlayerInfo.get(player);
        ILockOnTarget lock = info == null ? null : info.getTargetingSkill();
        return lock == null || !lock.isLockedOn() ? null : lock.getCurrentTarget();
    }

    @Override
    public boolean canUse(EntityPlayer player) {
        if (!super.canUse(player) || this.isActive() || !PlayerUtils.isSwordOrProvider(player.getHeldItemMainhand(), this)) {
            return false;
        }
        Entity current = getLockedTarget(player);
        return current instanceof EntityLivingBase && !current.isDead && player.getDistanceSq(current) <= 100.0D;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean canExecute(EntityPlayer player) {
        return Minecraft.getMinecraft().gameSettings.keyBindUseItem.isKeyDown() && this.canUse(player);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean isKeyListener(Minecraft mc, KeyBinding key, boolean isLockedOn) {
        return isLockedOn && key == mc.gameSettings.keyBindAttack;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean keyPressed(Minecraft mc, KeyBinding key, EntityPlayer player) {
        if (this.canExecute(player) && this.activate(player)) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
            return true;
        }
        return false;
    }

    @Override
    protected boolean onActivated(World world, EntityPlayer player) {
        this.target = getLockedTarget(player);
        if (!(this.target instanceof EntityLivingBase) || this.target.isDead) {
            return false;
        }
        this.setTrajectory(player);
        this.phase = WINDUP;
        this.phaseTimer = BladeThrustConfig.windupTicks;
        this.firstHit = false;
        this.secondHit = false;
        this.dual = PlayerUtils.isSword(player.getHeldItemOffhand());

        if (!world.isRemote) {
            PlayerUtils.playSoundAtEntity(world, player, ModSounds.SWORD_MISS, SoundCategory.PLAYERS, 0.6F, 0.8F);
            DSSPlayerInfo info = DSSPlayerInfo.get(player);
            int cooldown = BladeThrustConfig.windupTicks + BladeThrustConfig.maxDashTicks
                    + (this.dual
                    ? BladeThrustConfig.secondWindupTicks + BladeThrustConfig.secondDashTicks + BladeThrustConfig.dualRecoveryTicks
                    : BladeThrustConfig.singleRecoveryTicks);
            info.setAttackCooldown(cooldown);
            info.setUseItemCooldown(cooldown);
        }
        return true;
    }

    @Override
    protected void onDeactivated(World world, EntityPlayer player) {
        this.target = null;
        this.trajectory = null;
        this.phase = IDLE;
        this.phaseTimer = 0;
        this.firstHit = false;
        this.secondHit = false;
        player.setSprinting(false);
        if (world.isRemote) {
            DSSPlayerInfo.get(player).setArmSwingProgress(0.0F, 0.0F);
        }
    }

    @Override
    public void onUpdate(EntityPlayer player) {
        if (this.phase == IDLE) {
            return;
        }
        if (this.target == null || this.target.isDead) {
            this.deactivate(player);
            return;
        }

        World world = player.world;
        --this.phaseTimer;

        if (this.phase == WINDUP) {
            if (world.isRemote) {
                float progress = this.getPhaseProgress(BladeThrustConfig.windupTicks);
                this.applyPose(player, STRIKE_POSE * progress * progress);
            }
            if (this.phaseTimer <= 0) {
                this.phase = DASHING;
                this.phaseTimer = BladeThrustConfig.maxDashTicks;
                if (world.isRemote) {
                    this.applyPose(player, STRIKE_POSE);
                }
            }
        } else if (this.phase == DASHING) {
            if (world.isRemote) {
                double speed = this.getThrustSpeed(player);
                player.motionX = this.trajectory.x * speed;
                player.motionY = -0.02D;
                player.motionZ = this.trajectory.z * speed;
                player.fallDistance = 0.0F;
                player.setSprinting(true);
                this.applyPose(player, STRIKE_POSE);
            }
            if (!this.firstHit && player.getDistanceSq(this.target) <= 4.0D) {
                this.firstHit = true;
                if (!world.isRemote) {
                    this.dealDamage(player, false);
                }
            }

            Vec3d relative = new Vec3d(player.posX - this.target.posX, 0.0D, player.posZ - this.target.posZ);
            boolean passed = relative.dotProduct(this.trajectory) > 0.5D;
            if (passed || this.phaseTimer <= 0) {
                if (this.dual && this.firstHit) {
                    this.setTrajectory(player);
                    this.phase = SECOND_WINDUP;
                    this.phaseTimer = BladeThrustConfig.secondWindupTicks;
                } else {
                    this.phase = RECOVERY;
                    this.phaseTimer = this.dual ? BladeThrustConfig.dualRecoveryTicks : BladeThrustConfig.singleRecoveryTicks;
                }
            }
        } else if (this.phase == SECOND_WINDUP) {
            if (world.isRemote) {
                float progress = this.getPhaseProgress(BladeThrustConfig.secondWindupTicks);
                this.applyPose(player, STRIKE_POSE - (STRIKE_POSE - WINDUP_PEAK_POSE) * (float)Math.sin(Math.PI * progress));
                double speed = this.getThrustSpeed(player) * 0.25D;
                player.motionX = this.trajectory.x * speed;
                player.motionY = -0.02D;
                player.motionZ = this.trajectory.z * speed;
                player.fallDistance = 0.0F;
                player.setSprinting(true);
            }
            if (this.phaseTimer <= 0) {
                this.phase = SECOND_DASHING;
                this.phaseTimer = BladeThrustConfig.secondDashTicks;
            }
        } else if (this.phase == SECOND_DASHING) {
            if (world.isRemote) {
                double speed = this.getThrustSpeed(player) * BladeThrustConfig.secondThrustSpeedRatio;
                player.motionX = this.trajectory.x * speed;
                player.motionY = -0.02D;
                player.motionZ = this.trajectory.z * speed;
                player.fallDistance = 0.0F;
                player.setSprinting(true);
                this.applyPose(player, STRIKE_POSE);
            }
            if (!world.isRemote && !this.secondHit && player.getDistanceSq(this.target) <= 16.0D) {
                this.secondHit = true;
                this.dealDamage(player, true);
            }
            if (this.phaseTimer <= 0) {
                this.phase = RECOVERY;
                this.phaseTimer = BladeThrustConfig.dualRecoveryTicks;
            }
        } else {
            if (world.isRemote) {
                player.motionX *= 0.5D;
                player.motionZ *= 0.5D;
            }
            if (this.phaseTimer <= 0) {
                this.deactivate(player);
            }
        }
    }

    private void dealDamage(EntityPlayer player, boolean second) {
        if (!(this.target instanceof EntityLivingBase) || this.target.isDead) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase)this.target;
        double moveSpeed = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
        double speedPercent = (moveSpeed / BASE_MOVE_SPEED - 1.0D) * 100.0D;
        if (speedPercent < 0.0D) {
            speedPercent = 0.0D;
        }
        float bonus = (float)Math.min(speedPercent / 10.0D * BladeThrustConfig.speedMultiplierPerTenPercent, BladeThrustConfig.maxSpeedMultiplierBonus);
        float attackDamage = (float)player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        float damage;
        if (second) {
            float secondBonus = Math.min(bonus, BladeThrustConfig.secondMaxSpeedMultiplierBonus);
            damage = attackDamage * (BladeThrustConfig.secondBaseMultiplier + secondBonus) * (float)this.level;
            living.hurtResistantTime = 0;
            living.hurtTime = 0;
        } else {
            double capPercent = BladeThrustConfig.maxSpeedMultiplierBonus / BladeThrustConfig.speedMultiplierPerTenPercent * 10.0D;
            float excess = (float)Math.max(0.0D, speedPercent - capPercent);
            float flat = Math.min(excess / 10.0F * BladeThrustConfig.flatDamagePerExcessTenPercent, BladeThrustConfig.maxFlatDamage);
            damage = attackDamage * (BladeThrustConfig.baseMultiplier + bonus) * (float)this.level + flat;
        }
        DamageSource source = DamageUtils.causeIndirectComboDamage(player, player);
        living.attackEntityFrom(source, damage);
        PlayerUtils.playSoundAtEntity(player.world, player, ModSounds.SWORD_STRIKE, SoundCategory.PLAYERS, 0.6F, 0.8F);
        DSSPlayerInfo.get(player).setAttackCooldown(BladeThrustConfig.dualRecoveryTicks);
    }

    private void setTrajectory(EntityPlayer player) {
        Vec3d direction = new Vec3d(this.target.posX - player.posX, 0.0D, this.target.posZ - player.posZ);
        if (direction.lengthSquared() < 1.0E-4D) {
            direction = new Vec3d(-Math.sin(Math.toRadians(player.rotationYaw)), 0.0D, Math.cos(Math.toRadians(player.rotationYaw)));
        }
        this.trajectory = direction.normalize();
    }

    private double getThrustSpeed(EntityPlayer player) {
        double moveSpeed = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
        double excess = Math.max(0.0D, moveSpeed - BASE_MOVE_SPEED);
        double speed = BladeThrustConfig.thrustBaseSpeed
                + BladeThrustConfig.thrustSpeedPerLevel * (double)(this.level - 1)
                + excess * BladeThrustConfig.thrustSpeedFromMoveSpeed;
        if (player.isInWater() || player.isElytraFlying()) {
            speed *= 0.15D;
        }
        return speed;
    }

    private float getPhaseProgress(int total) {
        if (total <= 0) {
            return 1.0F;
        }
        return 1.0F - (float)this.phaseTimer / (float)total;
    }

    @SideOnly(Side.CLIENT)
    private void applyPose(EntityPlayer player, float pose) {
        DSSPlayerInfo.get(player).setArmSwingProgress(pose, pose);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean isAnimating() {
        return this.phase == WINDUP || this.phase == DASHING || this.phase == SECOND_WINDUP || this.phase == SECOND_DASHING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean onRenderTick(EntityPlayer player, float partialTickTime) {
        if (this.target != null && this.isAnimating()) {
            double dx = this.target.posX - player.posX;
            double dz = this.target.posZ - player.posZ;
            if (dx * dx + dz * dz > 1.0E-4D) {
                float yaw = (float)Math.atan2(dz, dx) * (180.0F / (float)Math.PI) - 90.0F;
                player.prevRotationYaw = player.rotationYaw;
                player.rotationYaw = MathHelper.wrapDegrees(yaw);
            }
        }
        return true;
    }
}
