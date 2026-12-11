package com.moos2333.moreswordarts.skills;

import com.moos2333.moreswordarts.config.HorizenCutConfig;
import dynamicswordskills.api.SkillGroup;
import dynamicswordskills.entity.DSSPlayerInfo;
import dynamicswordskills.network.PacketDispatcher;
import dynamicswordskills.network.bidirectional.ActionTimePacket;
import dynamicswordskills.skills.ILockOnTarget;
import dynamicswordskills.skills.SkillActive;
import dynamicswordskills.skills.Skills;
import dynamicswordskills.util.PlayerUtils;
import dynamicswordskills.util.TargetUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class HorizenCut extends SkillActive {

    private static final int IDLE = 0;
    private static final int WINDUP = 1;
    private static final int ACTIVE = 2;
    private static final int RECOVERY = 3;

    private int phase = IDLE;
    private int phaseTimer = 0;
    private int immobilizeTimer = 0;
    private boolean dual = false;
    private boolean firstHit = false;
    private boolean secondLaunched = false;
    private int secondTimer = 0;
    private Entity target;

    @SideOnly(Side.CLIENT)
    private long lastClickTime;

    public HorizenCut(String translationKey) {
        super(translationKey);
        this.addDefaultTooltip();
    }

    private HorizenCut(HorizenCut skill) {
        super(skill);
    }

    @Override
    public HorizenCut newInstance() {
        return new HorizenCut(this);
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
        desc.add(new TextComponentTranslation(this.getTranslationKey() + ".info.damage", String.valueOf((int)(HorizenCutConfig.singleMultiplierPerLevel * this.level * 100.0F))).getUnformattedText());
        desc.add(new TextComponentTranslation(this.getTranslationKey() + ".info.dual", String.valueOf((int)(HorizenCutConfig.dualMultiplierPerLevel * this.level * 100.0F))).getUnformattedText());
        desc.add(this.getExhaustionDisplay(this.getExhaustion()));
    }

    @Override
    public boolean isActive() {
        return this.phase != IDLE || this.immobilizeTimer > 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean isAnimating() {
        return this.phase == WINDUP || this.phase == ACTIVE;
    }

    @Override
    protected float getExhaustion() {
        return Math.max(1.0F, HorizenCutConfig.exhaustion - 0.2F * this.level);
    }

    private Entity getTarget(EntityPlayer player) {
        ILockOnTarget lock = DSSPlayerInfo.get(player).getTargetingSkill();
        if (lock != null && lock.isLockedOn() && lock.getCurrentTarget() instanceof EntityLivingBase) {
            Entity locked = lock.getCurrentTarget();
            if (TargetUtils.canReachTarget(player, locked)) {
                return locked;
            }
        }
        return null;
    }

    @Override
    public boolean canUse(EntityPlayer player) {
        if (!super.canUse(player) || this.phase != IDLE || this.immobilizeTimer > 0) {
            return false;
        }
        if (!PlayerUtils.isSwordOrProvider(player.getHeldItemMainhand(), this)) {
            return false;
        }
        return this.getTarget(player) != null;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean canExecute(EntityPlayer player) {
        return this.canUse(player);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean isKeyListener(Minecraft mc, KeyBinding key, boolean isLockedOn) {
        return isLockedOn && key == mc.gameSettings.keyBindAttack;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean keyPressed(Minecraft mc, KeyBinding key, EntityPlayer player) {
        if (!DSSPlayerInfo.get(player).canAttack()) {
            return false;
        }
        long now = System.currentTimeMillis();
        boolean doubleClick = now - this.lastClickTime <= (long)HorizenCutConfig.doubleClickWindowTicks * 50L;
        this.lastClickTime = now;

        if (doubleClick && this.canExecute(player)) {
            return this.activate(player);
        }
        return false;
    }

    @Override
    protected boolean onActivated(World world, EntityPlayer player) {
        this.target = this.getTarget(player);
        if (this.target == null) {
            return false;
        }
        this.dual = PlayerUtils.isSword(player.getHeldItemOffhand());
        this.phase = WINDUP;
        this.phaseTimer = HorizenCutConfig.windupTicks;
        this.firstHit = false;
        this.secondLaunched = false;
        this.secondTimer = 0;
        return true;
    }

    @Override
    protected void onDeactivated(World world, EntityPlayer player) {
        this.phase = IDLE;
        this.phaseTimer = 0;
        this.target = null;
        this.firstHit = false;
        this.secondLaunched = false;
        this.secondTimer = 0;
        if (world.isRemote) {
            DSSPlayerInfo.get(player).setArmSwingProgress(0.0F, 0.0F);
        }
    }

    @Override
    public void onUpdate(EntityPlayer player) {
        World world = player.world;

        if (this.immobilizeTimer > 0) {
            --this.immobilizeTimer;
            if (!world.isRemote) {
                player.motionX = 0.0D;
                player.motionZ = 0.0D;
                player.jumpMovementFactor = 0.0F;
                DSSPlayerInfo.get(player).setAttackCooldown(50);
                if (this.immobilizeTimer == 0) {
                    this.clearState(player);
                }
            }
            return;
        }

        if (this.phase == IDLE) {
            return;
        }

        if (this.target == null || this.target.isDead || !TargetUtils.canReachTarget(player, this.target)) {
            this.phase = RECOVERY;
            this.phaseTimer = HorizenCutConfig.recoveryTicks;
            return;
        }

        --this.phaseTimer;

        if (this.phase == WINDUP) {
            if (world.isRemote) {
                float progress = 1.0F - (float)this.phaseTimer / (float)Math.max(1, HorizenCutConfig.windupTicks);
                DSSPlayerInfo.get(player).setArmSwingProgress(progress * 0.5F, progress * 0.5F);
            }
            if (this.phaseTimer <= 0) {
                this.phase = ACTIVE;
                this.phaseTimer = (this.dual ? HorizenCutConfig.secondHitDelayTicks : 2) + HorizenCutConfig.recoveryTicks;
                this.secondTimer = HorizenCutConfig.secondHitDelayTicks;
                if (world.isRemote) {
                    player.resetCooldown();
                    Minecraft.getMinecraft().playerController.attackEntity(player, this.target);
                    DSSPlayerInfo.get(player).setArmSwingProgress(0.5F, 0.5F);
                }
            }
        } else if (this.phase == ACTIVE) {
            if (world.isRemote && this.dual && !this.secondLaunched) {
                if (--this.secondTimer <= 0) {
                    this.secondLaunched = true;
                    player.resetCooldown();
                    Minecraft.getMinecraft().playerController.attackEntity(player, this.target);
                }
            }
            if (this.phaseTimer <= 0) {
                this.phase = RECOVERY;
                this.phaseTimer = HorizenCutConfig.recoveryTicks;
            }
        } else {
            if (this.phaseTimer <= 0) {
                this.deactivate(player);
            }
        }
    }

    @Override
    public float onImpact(EntityPlayer player, EntityLivingBase entity, float amount) {
        if (entity != this.target || this.phase != ACTIVE) {
            return amount;
        }
        if (this.dual) {
            this.firstHit = !this.firstHit;
            return amount * HorizenCutConfig.dualMultiplierPerLevel * this.level;
        }
        if (!this.firstHit) {
            this.firstHit = true;
            return amount * HorizenCutConfig.singleMultiplierPerLevel * this.level;
        }
        return amount;
    }

    @Override
    public boolean onBeingAttacked(EntityPlayer player, DamageSource source) {
        if (this.phase == IDLE && this.immobilizeTimer == 0) {
            return false;
        }
        this.immobilizeTimer = HorizenCutConfig.immobilizeTicks;
        this.phase = IDLE;
        this.secondTimer = 0;
        if (!player.world.isRemote && player instanceof EntityPlayerMP) {
            DSSPlayerInfo info = DSSPlayerInfo.get(player);
            info.setAttackCooldown(50);
            PacketDispatcher.sendTo(new ActionTimePacket(info.getAttackTime(), true), (EntityPlayerMP)player);
        }
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean onRenderTick(EntityPlayer player, float partialTickTime) {
        return this.isAnimating();
    }

    private void clearState(EntityPlayer player) {
        this.phase = IDLE;
        this.phaseTimer = 0;
        this.target = null;
        this.firstHit = false;
        this.secondTimer = 0;
        player.jumpMovementFactor = 0.02F;
    }
}
