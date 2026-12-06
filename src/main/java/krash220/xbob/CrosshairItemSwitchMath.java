package krash220.xbob;

import krash220.xbob.game.api.math.MatrixStack;

/**
 * Pure dimensionless / world-space projection math for the Option A item-switch channel.
 * Contains zero screen-pixel constants so behavior scales identically across resolutions,
 * GUI scales, and aspect ratios.
 */
public final class CrosshairItemSwitchMath {

    /** Original CrosshairBobbing world-space base translation for item switching. */
    public static final float BASE_OFFSET_X = 0.08f;
    public static final float BASE_OFFSET_Y = -0.30f;

    private static final double EPSILON = 1.0e-7;

    private CrosshairItemSwitchMath() {
    }

    /**
     * Applies smooth radial hyperbolic-tangent soft saturation in NDC space.
     * Preserves offset direction, approaches linear identity for small offsets,
     * and strictly bounds magnitude to {@code < maxNdc}.
     */
    public static boolean applyRadialSoftCap(float dx, float dy, float maxNdc, float[] outDeltaXY) {
        if (!(maxNdc > 0.0f)) {
            outDeltaXY[0] = 0.0f;
            outDeltaXY[1] = 0.0f;
            return false;
        }
        double mag = Math.hypot(dx, dy);
        if (!(mag > EPSILON)) {
            outDeltaXY[0] = 0.0f;
            outDeltaXY[1] = 0.0f;
            return false;
        }
        double clampedMag = maxNdc * Math.tanh(mag / maxNdc);
        double scale = clampedMag / mag;
        outDeltaXY[0] = (float) (dx * scale);
        outDeltaXY[1] = (float) (dy * scale);
        return true;
    }

    /**
     * Projects the decoupled item-switch translation through {@code cameraMatrix} at
     * {@code max(visualDepth, minDepth)} and applies radial NDC soft-clamping.
     *
     * @param cameraMatrix    active camera matrix (projection * bob/distortion/modCamera), without item translation
     * @param visualDepth     smoothed visual center ray depth in world blocks
     * @param itemPulse       normalized switch pulse amplitude in [0, 1]
     * @param strength        dimensionless intensity multiplier in [0, 1]
     * @param minDepth        independent minimum reference depth in world blocks for the item channel
     * @param maxNdc          dimensionless radial NDC soft-clamp ceiling (fraction of viewport half-extent)
     * @param horizontalScale dimensionless horizontal drift attenuation in [0, 1]
     * @param baseScratch     reusable 4-float buffer
     * @param shiftedScratch  reusable 4-float buffer
     * @param outDeltaXY      output 2-float buffer receiving clamped (deltaNdcX, deltaNdcY)
     * @return {@code true} if a nonzero NDC offset was written to {@code outDeltaXY}
     */
    public static boolean computeItemSwitchNdcOffset(
            MatrixStack cameraMatrix,
            float visualDepth,
            float itemPulse,
            float strength,
            float minDepth,
            float maxNdc,
            float horizontalScale,
            float[] baseScratch,
            float[] shiftedScratch,
            float[] outDeltaXY) {
        if (!(itemPulse > 0.0f) || !(strength > 0.0f) || !(maxNdc > 0.0f)) {
            outDeltaXY[0] = 0.0f;
            outDeltaXY[1] = 0.0f;
            return false;
        }

        float clampedPulse = CrosshairEasing.clamp01(itemPulse);
        float clampedStrength = CrosshairEasing.clamp(strength, CrosshairConfig.MIN_ITEM_SWITCH_STRENGTH, CrosshairConfig.MAX_ITEM_SWITCH_STRENGTH);
        float clampedHoriz = CrosshairEasing.clamp01(horizontalScale);
        float effectiveDepth = Math.max(
                Math.max(visualDepth, CrosshairAnimationState.MIN_DEPTH),
                Math.max(minDepth, CrosshairAnimationState.MIN_DEPTH));

        float tx = clampedPulse * BASE_OFFSET_X * clampedStrength * clampedHoriz;
        float ty = clampedPulse * BASE_OFFSET_Y * clampedStrength;

        cameraMatrix.transformPoint(0.0f, 0.0f, -effectiveDepth, 1.0f, baseScratch);
        cameraMatrix.transformPoint(tx, ty, -effectiveDepth, 1.0f, shiftedScratch);

        float baseW = baseScratch[3];
        float shiftedW = shiftedScratch[3];
        if (baseW == 0.0f || shiftedW == 0.0f || Float.isNaN(baseW) || Float.isNaN(shiftedW)) {
            outDeltaXY[0] = 0.0f;
            outDeltaXY[1] = 0.0f;
            return false;
        }

        float rawDx = shiftedScratch[0] / shiftedW - baseScratch[0] / baseW;
        float rawDy = shiftedScratch[1] / shiftedW - baseScratch[1] / baseW;
        if (Float.isNaN(rawDx) || Float.isNaN(rawDy) || Float.isInfinite(rawDx) || Float.isInfinite(rawDy)) {
            outDeltaXY[0] = 0.0f;
            outDeltaXY[1] = 0.0f;
            return false;
        }

        return applyRadialSoftCap(rawDx, rawDy, maxNdc, outDeltaXY);
    }
}
