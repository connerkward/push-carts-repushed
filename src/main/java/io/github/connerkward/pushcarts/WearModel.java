package io.github.connerkward.pushcarts;

/** Pure wear arithmetic, no Minecraft types (unit-testable). Wear is 0 (new wheels) .. 100 (broken). */
public final class WearModel {
    public static final float MAX_WEAR = 100f;

    public enum State { SOUND, WORN, DAMAGED, BROKEN }

    private WearModel() {}

    /** Wear after hauling {@code dist} blocks, clamped to [0, MAX_WEAR]. */
    public static float accrue(float wear, double dist, double terrainMult, double loadMult, double blocksPerPoint) {
        if (dist <= 0 || blocksPerPoint <= 0) return clamp(wear);
        return clamp(wear + (float) (dist * terrainMult * loadMult / blocksPerPoint));
    }

    /** SOUND below 40, WORN below 75, DAMAGED below 100, BROKEN at 100. */
    public static State state(float wear) {
        if (wear >= MAX_WEAR) return State.BROKEN;
        if (wear >= 75f) return State.DAMAGED;
        if (wear >= 40f) return State.WORN;
        return State.SOUND;
    }

    /** 1 + fill * cap: a full cart wears (1 + cap) times faster. */
    public static double loadMultiplier(double fill, double cap) {
        return 1.0 + Math.max(0.0, Math.min(1.0, fill)) * cap;
    }

    public static int conditionPercent(float wear) { return Math.round(MAX_WEAR - clamp(wear)); }

    private static float clamp(float w) { return Math.max(0f, Math.min(MAX_WEAR, w)); }
}
