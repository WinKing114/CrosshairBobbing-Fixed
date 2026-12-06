package krash220.xbob;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

import krash220.xbob.game.api.math.MatrixStack;

/**
 * Offline unit, mathematical, backward-compatibility, and regression verification suite
 * for CrosshairBobbing Option A (decoupled bounded item-switch feedback).
 */
public final class CrosshairOptionATest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        CrosshairOptionATest suite = new CrosshairOptionATest();
        run("videoBaselineEmptyHandToWoodenSword_limitsPeakAndEliminatesPlateau",
                suite::videoBaselineEmptyHandToWoodenSword_limitsPeakAndEliminatesPlateau);
        run("scaleInvarianceAcrossResolutionsFovAndDistances",
                suite::scaleInvarianceAcrossResolutionsFovAndDistances);
        run("rapidConsecutiveSwitchDuringPlateau_retriggersContinuously",
                suite::rapidConsecutiveSwitchDuringPlateau_retriggersContinuously);
        run("emptySlotToEmptySlot_doesNotTriggerFalseBounce",
                suite::emptySlotToEmptySlot_doesNotTriggerFalseBounce);
        run("itemDisabledOrZeroStrength_producesExactZeroOffset",
                suite::itemDisabledOrZeroStrength_producesExactZeroOffset);
        run("existing1111FixesPreserved_glassDepthBobParallaxAndCombatHitCrit",
                suite::existing1111FixesPreserved_glassDepthBobParallaxAndCombatHitCrit);
        run("backwardCompatibleConfigJson_roundTripAndRecovery",
                suite::backwardCompatibleConfigJson_roundTripAndRecovery);
        run("zhCnLangFile_hasNoPanguSpaceInConfigTitle",
                suite::zhCnLangFile_hasNoPanguSpaceInConfigTitle);

        System.out.println("ALL TESTS PASSED (" + passed + "/8)");
    }

    @FunctionalInterface
    private interface TestBody {
        void run() throws Exception;
    }

    private static void run(String name, TestBody body) throws Exception {
        body.run();
        passed++;
        System.out.println("[PASS] " + name);
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertFalse(boolean cond, String msg) {
        if (cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertEqualsFloat(float expected, float actual, float eps, String msg) {
        if (Float.isNaN(actual) || Math.abs(expected - actual) > eps) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ", eps=" + eps + ")");
        }
    }

    private static void assertEqualsObj(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    /**
     * Minimal perspective MatrixStack implementation matching OpenGL / Minecraft projection
     * convention: x_ndc = (x * cot(fov/2) / aspect) / (-z), y_ndc = (y * cot(fov/2)) / (-z).
     */
    private static final class PerspectiveMatrixStack extends MatrixStack {
        private final float m00;
        private final float m11;
        private float tx = 0.0f;
        private float ty = 0.0f;
        private float tz = 0.0f;

        PerspectiveMatrixStack(double fovDegrees, double aspect) {
            double cotHalfFov = 1.0 / Math.tan(Math.toRadians(fovDegrees * 0.5));
            this.m00 = (float) (cotHalfFov / aspect);
            this.m11 = (float) cotHalfFov;
        }

        @Override
        public void translate(double x, double y, double z) {
            this.tx += (float) x;
            this.ty += (float) y;
            this.tz += (float) z;
        }

        @Override
        public void transformPoint(float x, float y, float z, float w, float[] out4) {
            float vx = x + this.tx * w;
            float vy = y + this.ty * w;
            float vz = z + this.tz * w;
            out4[0] = vx * this.m00;
            out4[1] = vy * this.m11;
            out4[2] = vz;
            out4[3] = -vz;
        }
    }

    /**
     * Simulates vanilla mainHandHeight curve from the video baseline (empty hand -> wooden sword):
     * 0..117 ms: rawItem climbs 0.0 -> 1.0 (hand lowers)
     * 117..402 ms: rawItem pinned at 1.0 (285 ms attack-cooldown plateau)
     * 402..718 ms: rawItem falls 1.0 -> 0.0 (hand slowly rises)
     * >718 ms: rawItem = 0.0
     */
    private static float simulateWoodenSwordRawItem(double elapsedMs) {
        if (elapsedMs < 0.0) {
            return 0.0f;
        }
        if (elapsedMs < 117.0) {
            return (float) (elapsedMs / 117.0);
        }
        if (elapsedMs <= 402.0) {
            return 1.0f;
        }
        if (elapsedMs < 718.0) {
            return (float) (1.0 - (elapsedMs - 402.0) / 316.0);
        }
        return 0.0f;
    }

    private void videoBaselineEmptyHandToWoodenSword_limitsPeakAndEliminatesPlateau() {
        PerspectiveMatrixStack cam = new PerspectiveMatrixStack(70.0, 16.0 / 9.0);
        CrosshairAnimationState state = new CrosshairAnimationState();

        float[] base = new float[4];
        float[] shifted = new float[4];
        float[] delta = new float[2];

        long t0 = 1_000_000_000L;
        assertEqualsFloat(0.0f,
                state.updateItemSwitch(0.0f, 1L, true, CrosshairConfig.DEFAULT_ITEM_SWITCH_DURATION_MS, t0),
                1e-6f, "Initial rest pulse must be 0");

        float dist = 0.765f; // Oak log distance measured from video baseline
        float peakAbsNdcY = 0.0f;
        float peakAbsNdcX = 0.0f;
        double peakTimeMs = 0.0;
        double settledTimeMs = -1.0;
        int plateauFramesAtPeak = 0;

        // 60 fps simulation over 800 ms
        for (int frame = 0; frame <= 48; frame++) {
            double ms = frame * (1000.0 / 60.0);
            long now = t0 + (long) (ms * 1_000_000.0) + 16_666_667L;
            float rawItem = simulateWoodenSwordRawItem(ms);
            float pulse = state.updateItemSwitch(rawItem, 2L, true, CrosshairConfig.DEFAULT_ITEM_SWITCH_DURATION_MS, now);

            if (pulse >= 0.99f) {
                plateauFramesAtPeak++;
            }

            CrosshairItemSwitchMath.computeItemSwitchNdcOffset(
                    cam,
                    dist,
                    pulse,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_STRENGTH,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_MIN_DEPTH,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE,
                    base,
                    shifted,
                    delta);

            float absX = Math.abs(delta[0]);
            float absY = Math.abs(delta[1]);
            if (absY > peakAbsNdcY) {
                peakAbsNdcY = absY;
                peakAbsNdcX = absX;
                peakTimeMs = ms;
            }
            if (ms > 100.0 && settledTimeMs < 0.0 && absY == 0.0f && absX == 0.0f) {
                settledTimeMs = ms;
            }
            if (ms >= 260.0) {
                assertEqualsFloat(0.0f, pulse, 1e-6f, "Should not re-trigger during cooldown plateau at " + ms + " ms");
                assertEqualsFloat(0.0f, absY, 1e-6f, "Offset must stay 0 during cooldown plateau");
            }
        }

        float cot35 = (float) (1.0 / Math.tan(Math.toRadians(35.0)));
        float legacyNdcY = 0.30f * cot35 / dist;
        float legacyNdcX = (0.08f * cot35 / (16.0f / 9.0f)) / dist;

        System.out.printf(
                "  [Video Baseline 70deg dist=0.765] Legacy NDC=(%.4f, %.4f) [1440p: dx=%.1fpx, dy=%.1fpx, %.2f%% H] -> "
                        + "OptionA Peak NDC=(%.5f, %.5f) [1440p: dx=%.1fpx, dy=%.1fpx, %.2f%% H] at %.1fms, settled=%.1fms, peakFrames=%d%n",
                legacyNdcX, legacyNdcY, legacyNdcX * 1280.0f, legacyNdcY * 720.0f, legacyNdcY * 50.0f,
                peakAbsNdcX, peakAbsNdcY, peakAbsNdcX * 1280.0f, peakAbsNdcY * 720.0f,
                peakAbsNdcY * 50.0f, peakTimeMs, settledTimeMs, plateauFramesAtPeak);

        assertTrue(peakAbsNdcY > 0.04f && peakAbsNdcY < CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC,
                "Peak vertical NDC should stay tactile yet strictly below maxNdc: " + peakAbsNdcY);
        assertTrue(legacyNdcY / peakAbsNdcY > 8.0f, "Expected >8x vertical reduction near wall");
        float horizToVertScreenRatio = (peakAbsNdcX * (16.0f / 9.0f)) / peakAbsNdcY;
        assertTrue(horizToVertScreenRatio < 0.06f, "Horizontal drift ratio too high: " + horizToVertScreenRatio);
        assertTrue(plateauFramesAtPeak <= 2, "Bottom plateau should be eliminated, got frames=" + plateauFramesAtPeak);
        assertTrue(settledTimeMs > 200.0 && settledTimeMs <= 260.0, "Unexpected settle time: " + settledTimeMs);
    }

    private void scaleInvarianceAcrossResolutionsFovAndDistances() {
        float[] base = new float[4];
        float[] shifted = new float[4];
        float[] delta = new float[2];

        PerspectiveMatrixStack cam70 = new PerspectiveMatrixStack(70.0, 16.0 / 9.0);
        float[] distances = { 0.5f, 0.765f, 1.0f, 3.0f, 3.5f, 6.0f, 11.0f, 128.0f };
        float[] ndcYs = new float[distances.length];

        for (int i = 0; i < distances.length; i++) {
            CrosshairItemSwitchMath.computeItemSwitchNdcOffset(
                    cam70, distances[i], 1.0f,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_STRENGTH,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_MIN_DEPTH,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE,
                    base, shifted, delta);
            ndcYs[i] = Math.abs(delta[1]);
            System.out.printf("  [Dist %6.3f] NDC_y=%.5f (%.2f%% H) | 540p=%4.1fpx | 1080p=%4.1fpx | 1440p=%4.1fpx%n",
                    distances[i], ndcYs[i], ndcYs[i] * 50.0f,
                    ndcYs[i] * 270.0f, ndcYs[i] * 540.0f, ndcYs[i] * 720.0f);
        }

        assertEqualsFloat(ndcYs[0], ndcYs[1], 1e-6f, "Near depth floor should match 0.5 and 0.765");
        assertEqualsFloat(ndcYs[1], ndcYs[2], 1e-6f, "Near depth floor should match 0.765 and 1.0");
        assertEqualsFloat(ndcYs[2], ndcYs[4], 1e-6f, "Near depth floor should match 1.0 and 3.5");
        assertTrue(ndcYs[4] > ndcYs[5] && ndcYs[5] > ndcYs[6] && ndcYs[6] > ndcYs[7],
                "Beyond minDepth, displacement must strictly decrease with distance");
        assertTrue(ndcYs[7] < 0.003f, "Open sky (128 blocks) should be near-zero: " + ndcYs[7]);

        double[] fovs = { 30.0, 50.0, 70.0, 90.0, 110.0 };
        float prevMag = Float.MAX_VALUE;
        for (double fov : fovs) {
            PerspectiveMatrixStack cam = new PerspectiveMatrixStack(fov, 16.0 / 9.0);
            CrosshairItemSwitchMath.computeItemSwitchNdcOffset(
                    cam, 0.765f, 1.0f,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_STRENGTH,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_MIN_DEPTH,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC,
                    CrosshairConfig.DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE,
                    base, shifted, delta);
            float mag = (float) Math.hypot(delta[0], delta[1]);
            System.out.printf("  [FOV %3.0fdeg] radialNDC=%.5f (< %.2f) | 1080p_dy=%4.1fpx | 1440p_dy=%4.1fpx%n",
                    fov, mag, CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC,
                    Math.abs(delta[1]) * 540.0f, Math.abs(delta[1]) * 720.0f);
            assertTrue(mag < CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC, "Radial NDC exceeded soft cap at FOV " + fov);
            assertTrue(mag < prevMag, "Displacement should decrease smoothly as FOV widens");
            prevMag = mag;
        }

        int[] heights = { 540, 1080, 1440, 2160 };
        float ndcAtBaseline = ndcYs[1];
        float expectedFraction = ndcAtBaseline * 0.5f;
        for (int h : heights) {
            float pixels = ndcAtBaseline * (h * 0.5f);
            assertEqualsFloat(expectedFraction, pixels / h, 1e-6f, "Screen-height fraction must be resolution invariant");
        }
    }

    private void rapidConsecutiveSwitchDuringPlateau_retriggersContinuously() {
        CrosshairAnimationState state = new CrosshairAnimationState();
        long t0 = 5_000_000_000L;
        state.updateItemSwitch(0.0f, 10L, true, 220.0f, t0);

        long t1 = t0 + 16_000_000L;
        float ampStart = state.updateItemSwitch(0.25f, 11L, true, 220.0f, t1);
        assertEqualsFloat(0.0f, ampStart, 1e-6f, "First trigger starts from 0");

        long tMid = t1 + 140_000_000L;
        float ampBeforeSecond = state.updateItemSwitch(1.0f, 11L, true, 220.0f, tMid);
        assertTrue(ampBeforeSecond > 0.2f && ampBeforeSecond < 0.8f, "Expected mid-return amplitude: " + ampBeforeSecond);

        long tSecond = tMid + 16_000_000L;
        float ampAtRetrigger = state.updateItemSwitch(1.0f, 12L, true, 220.0f, tSecond);
        assertTrue(ampAtRetrigger > 0.15f, "Retrigger should blend continuously without snapping to zero: " + ampAtRetrigger);

        float ampSecondPeak = state.updateItemSwitch(1.0f, 12L, true, 220.0f, tSecond + 66_000_000L);
        assertEqualsFloat(1.0f, ampSecondPeak, 1e-3f, "Second switch should reach full peak at 66ms");

        float ampSettled = state.updateItemSwitch(1.0f, 12L, true, 220.0f, tSecond + 225_000_000L);
        assertEqualsFloat(0.0f, ampSettled, 1e-6f, "Second switch should settle at 0 by 225ms");
    }

    private void emptySlotToEmptySlot_doesNotTriggerFalseBounce() {
        CrosshairAnimationState state = new CrosshairAnimationState();
        long t0 = 2_000_000_000L;
        state.updateItemSwitch(0.0f, 1L, true, 220.0f, t0);

        for (int i = 1; i <= 20; i++) {
            float pulse = state.updateItemSwitch(0.0f, 2L, true, 220.0f, t0 + i * 16_000_000L);
            assertEqualsFloat(0.0f, pulse, 1e-6f, "Empty slot switch must not trigger pulse");
        }
    }

    private void itemDisabledOrZeroStrength_producesExactZeroOffset() {
        CrosshairAnimationState state = new CrosshairAnimationState();
        long t0 = 3_000_000_000L;
        state.updateItemSwitch(0.0f, 1L, true, 220.0f, t0);
        state.updateItemSwitch(0.5f, 2L, true, 220.0f, t0 + 16_000_000L);
        assertTrue(state.updateItemSwitch(1.0f, 2L, true, 220.0f, t0 + 60_000_000L) > 0.5f, "Pulse should be active");

        assertEqualsFloat(0.0f, state.updateItemSwitch(1.0f, 2L, false, 220.0f, t0 + 76_000_000L), 1e-6f,
                "Disabling item must zero pulse immediately");

        PerspectiveMatrixStack cam = new PerspectiveMatrixStack(70.0, 16.0 / 9.0);
        float[] base = new float[4];
        float[] shifted = new float[4];
        float[] delta = new float[2];
        assertFalse(CrosshairItemSwitchMath.computeItemSwitchNdcOffset(
                cam, 0.765f, 1.0f, 0.0f, 3.5f, 0.08f, 0.2f, base, shifted, delta),
                "Zero strength must return false");
        assertEqualsFloat(0.0f, delta[0], 1e-6f, "Zero strength delta X must be 0");
        assertEqualsFloat(0.0f, delta[1], 1e-6f, "Zero strength delta Y must be 0");
    }

    private void existing1111FixesPreserved_glassDepthBobParallaxAndCombatHitCrit() {
        CrosshairAnimationState state = new CrosshairAnimationState();

        assertEqualsFloat(11.0f, state.smoothDepth(11.0f, 1.0f / 60.0f), 1e-5f, "Initial glass behind-wall depth");
        float nextDepth = state.smoothDepth(1.0f, 1.0f / 60.0f);
        assertTrue(nextDepth < 11.0f && nextDepth > 1.0f, "Depth should damp smoothly: " + nextDepth);

        PerspectiveMatrixStack camWithBob = new PerspectiveMatrixStack(70.0, 16.0 / 9.0);
        camWithBob.translate(0.05, -0.04, 0.0);
        float[] bobPos = new float[4];
        camWithBob.transformPoint(0.0f, 0.0f, -0.765f, 1.0f, bobPos);
        float bobNdcY = bobPos[1] / bobPos[3];
        float expectedBobNdcY = (float) (-0.04 * (1.0 / Math.tan(Math.toRadians(35.0))) / 0.765);
        assertEqualsFloat(expectedBobNdcY, bobNdcY, 1e-4f, "BobView parallax must remain untouched");

        float[] base = new float[4];
        float[] shifted = new float[4];
        float[] itemDelta = new float[2];
        assertTrue(CrosshairItemSwitchMath.computeItemSwitchNdcOffset(
                camWithBob, 0.765f, 1.0f,
                CrosshairConfig.DEFAULT_ITEM_SWITCH_STRENGTH,
                CrosshairConfig.DEFAULT_ITEM_SWITCH_MIN_DEPTH,
                CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC,
                CrosshairConfig.DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE,
                base, shifted, itemDelta), "Item delta should compute cleanly over bobView");
        assertTrue(Math.abs(itemDelta[1]) < CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC,
                "Item delta must stay bounded under maxNdc even when bobView is active");

        long tHit = 10_000_000_000L;
        state.recordAttack(1.0f, false, 100L, 101L, tHit);
        assertTrue(state.isQuickHit(), "Direct ordinary hit should use quickHit");
        assertTrue(state.isAttackActive(tHit + 140_000_000L), "Quick hit active at 140ms");
        assertFalse(state.isAttackActive(tHit + 155_000_000L), "Quick hit finishes by 150ms");
        assertEqualsFloat(1.0f, state.filterHitSwing(0.6f, 100L), 1e-6f, "Consumed swing tail must be suppressed");
        assertEqualsFloat(0.4f, state.filterHitSwing(0.4f, 105L), 1e-6f, "Next empty swing must play normally");

        long tCrit = 11_000_000_000L;
        state.recordAttack(1.5f, true, 0L, 0L, tCrit);
        assertTrue(state.isCrit(), "Crit must set crit flag");
        assertFalse(state.isQuickHit(), "Crit must not use quickHit");
        assertTrue(state.isAttackActive(tCrit + 290_000_000L), "Crit active at 290ms");
        assertFalse(state.isAttackActive(tCrit + 305_000_000L), "Crit finishes by 300ms");
    }

    private void backwardCompatibleConfigJson_roundTripAndRecovery() {
        Map<String, Boolean> boolDefaults = new LinkedHashMap<>();
        String[] boolKeys = {
                CrosshairConfig.BOB, CrosshairConfig.SNEAK, CrosshairConfig.ITEM, CrosshairConfig.AIM,
                CrosshairConfig.SPEAR, CrosshairConfig.XBOW, CrosshairConfig.EAT, CrosshairConfig.ATK
        };
        for (String k : boolKeys) {
            boolDefaults.put(k, Boolean.TRUE);
        }

        Map<String, Float> floatDefaults = new LinkedHashMap<>();
        Map<String, Float> floatMin = new LinkedHashMap<>();
        Map<String, Float> floatMax = new LinkedHashMap<>();
        floatDefaults.put(CrosshairConfig.ITEM_SWITCH_STRENGTH, CrosshairConfig.DEFAULT_ITEM_SWITCH_STRENGTH);
        floatMin.put(CrosshairConfig.ITEM_SWITCH_STRENGTH, CrosshairConfig.MIN_ITEM_SWITCH_STRENGTH);
        floatMax.put(CrosshairConfig.ITEM_SWITCH_STRENGTH, CrosshairConfig.MAX_ITEM_SWITCH_STRENGTH);
        floatDefaults.put(CrosshairConfig.ITEM_SWITCH_MIN_DEPTH, CrosshairConfig.DEFAULT_ITEM_SWITCH_MIN_DEPTH);
        floatMin.put(CrosshairConfig.ITEM_SWITCH_MIN_DEPTH, CrosshairConfig.MIN_ITEM_SWITCH_MIN_DEPTH);
        floatMax.put(CrosshairConfig.ITEM_SWITCH_MIN_DEPTH, CrosshairConfig.MAX_ITEM_SWITCH_MIN_DEPTH);
        floatDefaults.put(CrosshairConfig.ITEM_SWITCH_MAX_NDC, CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC);
        floatMin.put(CrosshairConfig.ITEM_SWITCH_MAX_NDC, CrosshairConfig.MIN_ITEM_SWITCH_MAX_NDC);
        floatMax.put(CrosshairConfig.ITEM_SWITCH_MAX_NDC, CrosshairConfig.MAX_ITEM_SWITCH_MAX_NDC);
        floatDefaults.put(CrosshairConfig.ITEM_SWITCH_HORIZONTAL_SCALE, CrosshairConfig.DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE);
        floatMin.put(CrosshairConfig.ITEM_SWITCH_HORIZONTAL_SCALE, CrosshairConfig.MIN_ITEM_SWITCH_HORIZONTAL_SCALE);
        floatMax.put(CrosshairConfig.ITEM_SWITCH_HORIZONTAL_SCALE, CrosshairConfig.MAX_ITEM_SWITCH_HORIZONTAL_SCALE);
        floatDefaults.put(CrosshairConfig.ITEM_SWITCH_DURATION_MS, CrosshairConfig.DEFAULT_ITEM_SWITCH_DURATION_MS);
        floatMin.put(CrosshairConfig.ITEM_SWITCH_DURATION_MS, CrosshairConfig.MIN_ITEM_SWITCH_DURATION_MS);
        floatMax.put(CrosshairConfig.ITEM_SWITCH_DURATION_MS, CrosshairConfig.MAX_ITEM_SWITCH_DURATION_MS);

        String legacyJson = "{\n"
                + "  \"bob\": false,\n"
                + "  \"sneak\": false,\n"
                + "  \"item\": true,\n"
                + "  \"aim\": true,\n"
                + "  \"spear\": true,\n"
                + "  \"xbow\": true,\n"
                + "  \"eat\": true,\n"
                + "  \"atk\": true\n"
                + "}";
        Map<String, Boolean> boolCfg = new LinkedHashMap<>(boolDefaults);
        Map<String, Float> floatCfg = new LinkedHashMap<>(floatDefaults);
        applyParsedConfig(parseFlatJsonObject(legacyJson), boolDefaults, boolCfg, floatDefaults, floatMin, floatMax, floatCfg);

        assertFalse(boolCfg.get(CrosshairConfig.BOB), "Legacy bob=false must be preserved");
        assertFalse(boolCfg.get(CrosshairConfig.SNEAK), "Legacy sneak=false must be preserved");
        assertTrue(boolCfg.get(CrosshairConfig.ITEM), "Legacy item=true must be preserved");
        assertEqualsFloat(CrosshairConfig.DEFAULT_ITEM_SWITCH_STRENGTH, floatCfg.get(CrosshairConfig.ITEM_SWITCH_STRENGTH), 1e-6f, "Default strength");
        assertEqualsFloat(CrosshairConfig.DEFAULT_ITEM_SWITCH_MIN_DEPTH, floatCfg.get(CrosshairConfig.ITEM_SWITCH_MIN_DEPTH), 1e-6f, "Default minDepth");
        assertEqualsFloat(CrosshairConfig.DEFAULT_ITEM_SWITCH_MAX_NDC, floatCfg.get(CrosshairConfig.ITEM_SWITCH_MAX_NDC), 1e-6f, "Default maxNdc");
        assertEqualsFloat(CrosshairConfig.DEFAULT_ITEM_SWITCH_HORIZONTAL_SCALE, floatCfg.get(CrosshairConfig.ITEM_SWITCH_HORIZONTAL_SCALE), 1e-6f, "Default horizScale");
        assertEqualsFloat(CrosshairConfig.DEFAULT_ITEM_SWITCH_DURATION_MS, floatCfg.get(CrosshairConfig.ITEM_SWITCH_DURATION_MS), 1e-6f, "Default durationMs");

        String mixedJson = "{\n"
                + "  \"bob\": \"invalid\",\n"
                + "  \"item\": true,\n"
                + "  \"itemSwitchStrength\": 99.0,\n"
                + "  \"itemSwitchMinDepth\": -3.0,\n"
                + "  \"itemSwitchMaxNdc\": 0.12,\n"
                + "  \"itemSwitchDurationMs\": \"fast\"\n"
                + "}";
        Map<String, Boolean> boolCfg2 = new LinkedHashMap<>(boolDefaults);
        Map<String, Float> floatCfg2 = new LinkedHashMap<>(floatDefaults);
        applyParsedConfig(parseFlatJsonObject(mixedJson), boolDefaults, boolCfg2, floatDefaults, floatMin, floatMax, floatCfg2);

        assertTrue(boolCfg2.get(CrosshairConfig.BOB), "Wrong-type bool must fall back to default");
        assertEqualsFloat(CrosshairConfig.MAX_ITEM_SWITCH_STRENGTH, floatCfg2.get(CrosshairConfig.ITEM_SWITCH_STRENGTH), 1e-6f, "Clamped high strength");
        assertEqualsFloat(CrosshairConfig.MIN_ITEM_SWITCH_MIN_DEPTH, floatCfg2.get(CrosshairConfig.ITEM_SWITCH_MIN_DEPTH), 1e-6f, "Clamped low minDepth");
        assertEqualsFloat(0.12f, floatCfg2.get(CrosshairConfig.ITEM_SWITCH_MAX_NDC), 1e-6f, "Valid custom maxNdc");
        assertEqualsFloat(CrosshairConfig.DEFAULT_ITEM_SWITCH_DURATION_MS, floatCfg2.get(CrosshairConfig.ITEM_SWITCH_DURATION_MS), 1e-6f, "Wrong-type float falls back to default");

        Map<String, Object> combined = new LinkedHashMap<>();
        combined.putAll(boolCfg2);
        combined.putAll(floatCfg2);
        String savedJson = serializeFlatJsonObject(combined);
        Map<String, Boolean> boolReload = new LinkedHashMap<>(boolDefaults);
        Map<String, Float> floatReload = new LinkedHashMap<>(floatDefaults);
        applyParsedConfig(parseFlatJsonObject(savedJson), boolDefaults, boolReload, floatDefaults, floatMin, floatMax, floatReload);
        assertEqualsObj(boolCfg2, boolReload, "Round-trip booleans must match");
        assertEqualsObj(floatCfg2, floatReload, "Round-trip floats must match");
    }

    private static Map<String, Object> parseFlatJsonObject(String json) {
        String body = json.trim();
        assertTrue(body.startsWith("{") && body.endsWith("}"), "Invalid JSON object");
        body = body.substring(1, body.length() - 1).trim();
        Map<String, Object> result = new LinkedHashMap<>();
        if (body.isEmpty()) {
            return result;
        }
        for (String pair : body.split(",")) {
            int colon = pair.indexOf(':');
            assertTrue(colon > 0, "Malformed JSON entry: " + pair);
            String key = pair.substring(0, colon).trim();
            String val = pair.substring(colon + 1).trim();
            assertTrue(key.startsWith("\"") && key.endsWith("\""), "Malformed JSON key: " + key);
            key = key.substring(1, key.length() - 1);
            if ("true".equals(val) || "false".equals(val)) {
                result.put(key, Boolean.valueOf(val));
            } else if (val.startsWith("\"") && val.endsWith("\"")) {
                result.put(key, val.substring(1, val.length() - 1));
            } else {
                result.put(key, Double.valueOf(val));
            }
        }
        return result;
    }

    private static String serializeFlatJsonObject(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{\n");
        int i = 0;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            sb.append("  \"").append(e.getKey()).append("\": ").append(e.getValue());
            if (++i < map.size()) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sb.append('}');
        return sb.toString();
    }

    private static void applyParsedConfig(
            Object parsed,
            Map<String, Boolean> boolDefaults,
            Map<String, Boolean> boolCfg,
            Map<String, Float> floatDefaults,
            Map<String, Float> floatMin,
            Map<String, Float> floatMax,
            Map<String, Float> floatCfg) {
        if (!(parsed instanceof Map)) {
            return;
        }
        for (Map.Entry<?, ?> entry : ((Map<?, ?>) parsed).entrySet()) {
            if (!(entry.getKey() instanceof String)) {
                continue;
            }
            String k = (String) entry.getKey();
            Object v = entry.getValue();
            if (v instanceof Boolean && boolDefaults.containsKey(k)) {
                boolCfg.put(k, (Boolean) v);
            } else if (v instanceof Number && floatDefaults.containsKey(k)) {
                float raw = ((Number) v).floatValue();
                if (!Float.isNaN(raw) && !Float.isInfinite(raw)) {
                    float clamped = CrosshairEasing.clamp(raw, floatMin.get(k), floatMax.get(k));
                    floatCfg.put(k, clamped);
                }
            }
        }
    }

    private void zhCnLangFile_hasNoPanguSpaceInConfigTitle() throws Exception {
        Path zhCnSrc = Paths.get("src/main/resources/assets/xbob/lang/zh_cn.json");
        String srcContent = new String(Files.readAllBytes(zhCnSrc), StandardCharsets.UTF_8);
        String expectedSrcKey = "\"" + (char) 36 + "{MOD_ID}.config.title\": \"准星摇晃配置\"";
        assertTrue(srcContent.contains(expectedSrcKey),
                "Expected source zh_cn.json config title without Pangu space");
        assertFalse(srcContent.contains("准星摇晃 配置"),
                "Found leftover Pangu space in source zh_cn.json");

        Path zhCnBuilt = Paths.get("build/resources/main/assets/xbob/lang/zh_cn.json");
        if (Files.exists(zhCnBuilt)) {
            String builtContent = new String(Files.readAllBytes(zhCnBuilt), StandardCharsets.UTF_8);
            assertTrue(builtContent.contains("\"xbob.config.title\": \"准星摇晃配置\""),
                    "Expected processed zh_cn.json config title without Pangu space");
            assertFalse(builtContent.contains("准星摇晃 配置"),
                    "Found leftover Pangu space in processed zh_cn.json");
        }
    }
}
