package com.eternalfurnace;

import net.minecraftforge.common.ForgeConfigSpec;

/** Stored in config/eternalfurnace-common.toml. The server's value applies in multiplayer. */
public final class EternalFurnaceConfig {

    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.DoubleValue SLOWDOWN;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        SLOWDOWN = builder
                .comment(
                        "How many times longer smelting takes on Hellfire Netherrack than on ordinary fuel.",
                        "1.0 = same speed as ordinary fuel.")
                .defineInRange("slowdown", 1.8D, 1.0D, 100.0D);
        SPEC = builder.build();
    }

    private EternalFurnaceConfig() {
    }

    /** Cooking time on Hellfire, rounded up to a whole tick. */
    public static int slowCookTime(int normalCookTime) {
        // The epsilon keeps exact products such as 200 * 1.8 from rounding up an extra tick.
        double scaled = Math.ceil(normalCookTime * SLOWDOWN.get() - 1.0E-6D);
        return (int) Math.min(Integer.MAX_VALUE, Math.max(1.0D, scaled));
    }
}
