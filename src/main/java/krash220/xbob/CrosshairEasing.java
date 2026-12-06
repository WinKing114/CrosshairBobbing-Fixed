package krash220.xbob;

/**
 * Allocation-free primitive math and easing helpers for crosshair animation.
 */
public final class CrosshairEasing {

    private CrosshairEasing() {
    }

    public static float clamp01(float x) {
        return x < 0.0f ? 0.0f : (x > 1.0f ? 1.0f : x);
    }

    public static float clamp(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /**
     * Frame-rate independent exponential damping toward {@code target}.
     */
    public static float damp(float current, float target, float rate, float dtSeconds) {
        if (current == target || dtSeconds <= 0.0f) {
            return current;
        }
        float alpha = 1.0f - (float) Math.exp(-rate * dtSeconds);
        return current + (target - current) * alpha;
    }

    /**
     * Smooth C-infinity hyperbolic-tangent soft saturation bounded strictly within {@code (-limit, limit)}.
     */
    public static float softCap(float value, float limit) {
        if (!(limit > 0.0f) || value == 0.0f) {
            return 0.0f;
        }
        return (float) (limit * Math.tanh((double) value / (double) limit));
    }

    /**
     * Cubic Hermite smoothstep decay from {@code 1.0} at {@code t = 0} to {@code 0.0} at {@code t = 1},
     * with zero first derivative at both endpoints.
     */
    public static float smoothstepDecay(float t) {
        float c = clamp01(t);
        float inv = 1.0f - c;
        return inv * inv * (1.0f + 2.0f * c);
    }

    /**
     * Unboxed equivalent of {@code interpolation(Math::sin, x, begin, end, false)}.
     */
    public static float sinInterp(double x, double begin, double end) {
        double cx = x < 0.0 ? 0.0 : (x > 1.0 ? 1.0 : x);
        return (float) Math.sin((end - begin) * cx + begin);
    }

    /**
     * Unboxed equivalent of {@code interpolation(MainMod::fract, x, begin, end, false)}.
     */
    public static float fractInterp(double x, double begin, double end) {
        double cx = x < 0.0 ? 0.0 : (x > 1.0 ? 1.0 : x);
        double v = (end - begin) * cx + begin;
        return (float) (v - Math.floor(v));
    }

    public static float progressNanos(long startNanos, long durationNanos, long nowNanos) {
        if (durationNanos <= 0L) {
            return 1.0f;
        }
        return clamp01((float) (nowNanos - startNanos) / (float) durationNanos);
    }
}
