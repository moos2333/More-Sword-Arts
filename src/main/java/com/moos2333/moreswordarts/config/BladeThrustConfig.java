package com.moos2333.moreswordarts.config;

import com.moos2333.moreswordarts.Tags;
import net.minecraftforge.common.config.Config;

@Config(modid = Tags.MOD_ID, category = "blade_thrust")
public class BladeThrustConfig {

    @Config.RangeDouble(min = 0.0D, max = 10.0D)
    public static float baseMultiplier = 0.34F;

    @Config.RangeDouble(min = 0.001D, max = 1.0D)
    public static float speedMultiplierPerTenPercent = 0.01F;

    @Config.RangeDouble(min = 0.0D, max = 10.0D)
    public static float maxSpeedMultiplierBonus = 0.36F;

    @Config.RangeDouble(min = 0.0D, max = 100.0D)
    public static float flatDamagePerExcessTenPercent = 1.0F;

    @Config.RangeDouble(min = 0.0D, max = 1000.0D)
    public static float maxFlatDamage = 10.0F;

    @Config.RangeDouble(min = 0.0D, max = 10.0D)
    public static float secondBaseMultiplier = 0.10F;

    @Config.RangeDouble(min = 0.0D, max = 10.0D)
    public static float secondMaxSpeedMultiplierBonus = 0.20F;

    @Config.RangeDouble(min = 0.0D, max = 100.0D)
    public static float exhaustion = 6.0F;

    @Config.RangeDouble(min = 0.1D, max = 50.0D)
    public static float thrustBaseSpeed = 0.60F;

    @Config.RangeDouble(min = 0.0D, max = 50.0D)
    public static float thrustSpeedPerLevel = 0.04F;

    @Config.RangeDouble(min = 0.0D, max = 50.0D)
    public static float thrustSpeedFromMoveSpeed = 1.50F;

    @Config.RangeDouble(min = 0.0D, max = 5.0D)
    public static float secondThrustSpeedRatio = 0.70F;

    @Config.RangeInt(min = 0, max = 40)
    public static int windupTicks = 5;

    @Config.RangeInt(min = 1, max = 200)
    public static int maxDashTicks = 22;

    @Config.RangeInt(min = 0, max = 100)
    public static int secondWindupTicks = 5;

    @Config.RangeInt(min = 1, max = 100)
    public static int secondDashTicks = 6;

    @Config.RangeInt(min = 0, max = 100)
    public static int singleRecoveryTicks = 3;

    @Config.RangeInt(min = 0, max = 100)
    public static int dualRecoveryTicks = 10;
}
