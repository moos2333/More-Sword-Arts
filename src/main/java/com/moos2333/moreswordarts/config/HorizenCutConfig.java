package com.moos2333.moreswordarts.config;

import com.moos2333.moreswordarts.Tags;
import net.minecraftforge.common.config.Config;

@Config(modid = Tags.MOD_ID, category = "horizen_cut")
public class HorizenCutConfig {

    @Config.RangeDouble(min = 0.0D, max = 10.0D)
    public static float singleMultiplierPerLevel = 1.0F;

    @Config.RangeDouble(min = 0.0D, max = 10.0D)
    public static float dualMultiplierPerLevel = 0.5F;

    @Config.RangeInt(min = 2, max = 30)
    public static int doubleClickWindowTicks = 8;

    @Config.RangeInt(min = 0, max = 20)
    public static int windupTicks = 3;

    @Config.RangeInt(min = 1, max = 40)
    public static int secondHitDelayTicks = 10;

    @Config.RangeInt(min = 0, max = 20)
    public static int recoveryTicks = 5;

    @Config.Comment("Duration of the immobilize penalty when struck. Uses DSS attack lockout (max 50 ticks).")
    @Config.RangeInt(min = 0, max = 50)
    public static int immobilizeTicks = 50;

    @Config.RangeDouble(min = 0.0D, max = 20.0D)
    public static float exhaustion = 12.0F;
}
