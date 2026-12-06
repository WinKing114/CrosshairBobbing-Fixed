package krash220.xbob;

import krash220.xbob.game.api.Config;

/**
 * Central configuration keys and registration for CrosshairBobbing.
 * Preserves all existing 1.10.1 boolean keys in {@code config/xbob.json}
 * and adds backward-compatible dimensionless / world-space Option A switch parameters.
 */
public final class CrosshairConfig {

    public static final String BOB = "bob";
    public static final String SNEAK = "sneak";
    public static final String ITEM = "item";
    public static final String AIM = "aim";
    public static final String SPEAR = "spear";
    public static final String XBOW = "xbow";
    public static final String EAT = "eat";
    public static final String ATK = "atk";

    /** Dimensionless intensity multiplier for item-switch impulse [0.0, 1.0]. */
    public static final String ITEM_SWITCH_STRENGTH = "itemSwitchStrength";
    /** Independent minimum projection depth (world blocks) for item-switch channel [0.5, 128.0]. */
    public static final String ITEM_SWITCH_MIN_DEPTH = "itemSwitchMinDepth";
    /** Dimensionless smooth NDC soft-clamp ceiling (fraction of viewport half-extent) [0.0, 0.5]. */
    public static final String ITEM_SWITCH_MAX_NDC = "itemSwitchMaxNdc";
    /** Dimensionless horizontal drift attenuation factor for item-switch impulse [0.0, 1.0]. */
    public static final String ITEM_SWITCH_HORIZONTAL_SCALE = "itemSwitchHorizontalScale";
    /** Decoupled item-switch pulse duration in milliseconds [60.0, 800.0]. */
    public static final String ITEM_SWITCH_DURATION_MS = "itemSwitchDurationMs";

    public static final float DEFAULT_ITEM_SWITCH_STRENGTH = 0.65f;
    public static final float MIN_ITEM_SWITCH_STRENGTH = 0.0f;
    public static final float MAX_ITEM_SWITCH_STRENGTH = 1.0f;

    public static final float DEFAULT_ITEM_SWITCH_MIN_DEPTH = 3.5f;
    public static final float MIN_ITEM_SWITCH_MIN_DEPTH = 0.5f;
    public static final float MAX_ITEM_SWITCH_MIN_DEPTH = 128.0f;

    public static final float DEFAULT_ITEM_SWITCH_MAX_NDC = 0.08f;
    public static final float MIN_ITEM_SWITCH_MAX_NDC = 0.0f;
    public static final float MAX_ITEM_SWITCH_MAX_NDC = 0.5f;

    public static final float DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE = 0.20f;
    public static final float MIN_ITEM_SWITCH_HORIZONTAL_SCALE = 0.0f;
    public static final float MAX_ITEM_SWITCH_HORIZONTAL_SCALE = 1.0f;

    public static final float DEFAULT_ITEM_SWITCH_DURATION_MS = 220.0f;
    public static final float MIN_ITEM_SWITCH_DURATION_MS = 60.0f;
    public static final float MAX_ITEM_SWITCH_DURATION_MS = 800.0f;

    private CrosshairConfig() {
    }

    public static void init() {
        Config.define(BOB, true);
        Config.define(SNEAK, true);
        Config.define(ITEM, true);
        Config.define(AIM, true);
        Config.define(SPEAR, true);
        Config.define(XBOW, true);
        Config.define(EAT, true);
        Config.define(ATK, true);

        Config.defineFloat(ITEM_SWITCH_STRENGTH, DEFAULT_ITEM_SWITCH_STRENGTH, MIN_ITEM_SWITCH_STRENGTH, MAX_ITEM_SWITCH_STRENGTH);
        Config.defineFloat(ITEM_SWITCH_MIN_DEPTH, DEFAULT_ITEM_SWITCH_MIN_DEPTH, MIN_ITEM_SWITCH_MIN_DEPTH, MAX_ITEM_SWITCH_MIN_DEPTH);
        Config.defineFloat(ITEM_SWITCH_MAX_NDC, DEFAULT_ITEM_SWITCH_MAX_NDC, MIN_ITEM_SWITCH_MAX_NDC, MAX_ITEM_SWITCH_MAX_NDC);
        Config.defineFloat(ITEM_SWITCH_HORIZONTAL_SCALE, DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE, MIN_ITEM_SWITCH_HORIZONTAL_SCALE, MAX_ITEM_SWITCH_HORIZONTAL_SCALE);
        Config.defineFloat(ITEM_SWITCH_DURATION_MS, DEFAULT_ITEM_SWITCH_DURATION_MS, MIN_ITEM_SWITCH_DURATION_MS, MAX_ITEM_SWITCH_DURATION_MS);

        Config.load();
        Config.registerGui();
    }

    public static boolean isEnabled(String key) {
        return Config.check(key);
    }

    public static float getFloat(String key) {
        return Config.getFloat(key);
    }

    public static float getItemSwitchStrength() {
        return Config.getFloat(ITEM_SWITCH_STRENGTH);
    }

    public static float getItemSwitchMinDepth() {
        return Config.getFloat(ITEM_SWITCH_MIN_DEPTH);
    }

    public static float getItemSwitchMaxNdc() {
        return Config.getFloat(ITEM_SWITCH_MAX_NDC);
    }

    public static float getItemSwitchHorizontalScale() {
        return Config.getFloat(ITEM_SWITCH_HORIZONTAL_SCALE);
    }

    public static float getItemSwitchDurationMs() {
        return Config.getFloat(ITEM_SWITCH_DURATION_MS);
    }
}
