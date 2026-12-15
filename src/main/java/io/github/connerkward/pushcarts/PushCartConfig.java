package io.github.connerkward.pushcarts;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/tradewind_push_carts-common.toml */
public final class PushCartConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue SLOWDOWN;
    public static final ModConfigSpec.DoubleValue LOAD_SLOWDOWN;
    public static final ModConfigSpec.IntValue STORAGE_ROWS;
    public static final ModConfigSpec.DoubleValue BLOCKS_PER_POINT;
    public static final ModConfigSpec.DoubleValue ROAD_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue LOAD_CAP;
    public static final ModConfigSpec.DoubleValue IRON_WEAR_PER_INGOT;
    public static final ModConfigSpec.BooleanValue MESSAGES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("pushCart");
        SLOWDOWN = b.comment("Walking-speed penalty on a player hauling the cart, empty (0.3 = 30% slower).")
                .defineInRange("slowdown", 0.3, 0.0, 0.9);
        LOAD_SLOWDOWN = b.comment("Extra speed penalty at a completely full cart, scaled by how full it is (0.3 = up to 30% more).")
                .defineInRange("loadSlowdown", 0.3, 0.0, 0.9);
        STORAGE_ROWS = b.comment("Rows of 9 slots in the cart's storage. Applies to carts spawned after a restart.")
                .defineInRange("storageRows", 1, 1, 3);
        b.pop();
        b.push("wear");
        BLOCKS_PER_POINT = b.comment("Blocks hauled off-road per wear point. 100 points = broken wheel, so the default 20 is 2000 blocks off-road.")
                .defineInRange("blocksPerPoint", 20.0, 0.01, 1_000_000.0);
        ROAD_MULTIPLIER = b.comment("Wear multiplier on blocks in tag tradewind_push_carts:roads (0.5 = roads halve wheel wear).")
                .defineInRange("roadMultiplier", 0.5, 0.0, 10.0);
        LOAD_CAP = b.comment("Extra wear at a completely full cart, scaled by how full it is (0.5 = up to +50%).")
                .defineInRange("loadCap", 0.5, 0.0, 10.0);
        IRON_WEAR_PER_INGOT = b.comment("Wheel wear removed by right-clicking the cart with an iron ingot.")
                .defineInRange("ironWearPerIngot", 35.0, 0.0, 100.0);
        b.pop();
        MESSAGES = b.comment("Action-bar messages on grab/release and wheel state changes.").define("messages", true);
        SPEC = b.build();
    }

    private PushCartConfig() {}
}
