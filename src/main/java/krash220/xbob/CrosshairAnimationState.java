package krash220.xbob;

/**
 * Monotonic nanosecond-precision animation state and frame-rate independent smoothers.
 */
public final class CrosshairAnimationState {

    public static final float MIN_ATTACK_SCALE = 1.4f;
    public static final float MAX_ATTACK_SCALE = 2.0f;
    public static final float MIN_ATTACK_DEGREES = 15.0f;
    public static final float MAX_ATTACK_DEGREES = 25.0f;
    private static final long QUICK_HIT_ANIM_NANOS = 150_000_000L;
    private static final long ATTACK_ANIM_NANOS = 200_000_000L;
    public static final long CRIT_ANIM_NANOS = 300_000_000L;
    public static final float CRIT_SCALE = 2.0f;

    static final float MIN_DEPTH = 0.5f;
    static final float MAX_DEPTH = 128.0f;

    /** Fraction of item-switch pulse spent dropping to peak; remainder returns smoothly to rest. */
    public static final float ITEM_SWITCH_DROP_RATIO = 0.30f;
    private static final float ITEM_SWITCH_ACTIVE_EPS = 0.02f;
    private static final long ITEM_SWITCH_PENDING_WINDOW_NANOS = 150_000_000L;

    private long lastFrameNanos = 0L;
    private float smoothedDepth;
    private boolean depthInitialized;

    private float smoothedAim = 0.0f;
    private float smoothedSneak = 0.0f;

    private boolean itemSwitchInitialized = false;
    private long lastItemSwitchId = 0L;
    private boolean itemSwitchArmed = true;
    private boolean itemSwitchPending = false;
    private long itemSwitchPendingNanos = 0L;
    private boolean itemPulseActive = false;
    private long itemPulseStartNanos = 0L;
    private long itemPulseDurationNanos = 220_000_000L;
    private float itemPulseStartAmp = 0.0f;
    private float itemPulseValue = 0.0f;

    private boolean isCrit = false;
    private int critDir = 1;
    private long attackAnimStartNanos = 0L;
    private long attackAnimDurationNanos = ATTACK_ANIM_NANOS;
    private long hitSwingId;
    private long hitInputSwingId;
    private float attackAnimDegree = 0.0f;
    private float attackAnimScale = 1.0f;
    private float attackDamage = 0.0f;

    public float beginFrame(long nowNanos) {
        if (this.lastFrameNanos == 0L) {
            this.lastFrameNanos = nowNanos;
            return 1.0f / 60.0f;
        }
        float dt = (float) (nowNanos - this.lastFrameNanos) * 1.0e-9f;
        this.lastFrameNanos = nowNanos;
        return CrosshairEasing.clamp(dt, 0.0f, 0.05f);
    }

    /**
     * Advances the decoupled item-switch short-pulse envelope.
     * Triggers once on switch edge (hotbar slot or held item change + active equip dip) and returns
     * cleanly in {@code durationMs} without waiting for vanilla's attack-cooldown hand-height plateau.
     */
    public float updateItemSwitch(float rawItem, long switchId, boolean enabled, float durationMs, long nowNanos) {
        float clampedRaw = CrosshairEasing.clamp01(rawItem);
        if (!enabled) {
            this.itemSwitchInitialized = true;
            this.lastItemSwitchId = switchId;
            this.itemSwitchArmed = clampedRaw <= ITEM_SWITCH_ACTIVE_EPS;
            this.itemSwitchPending = false;
            this.itemPulseActive = false;
            this.itemPulseValue = 0.0f;
            return 0.0f;
        }

        if (!this.itemSwitchInitialized) {
            this.itemSwitchInitialized = true;
            this.lastItemSwitchId = switchId;
            this.itemSwitchArmed = clampedRaw <= ITEM_SWITCH_ACTIVE_EPS;
            this.itemSwitchPending = false;
            this.itemPulseActive = false;
            this.itemPulseValue = 0.0f;
            return 0.0f;
        }

        // Advance any currently active pulse first so rapid re-triggers blend continuously from current amplitude.
        float currentAmp = this.evaluateItemPulse(nowNanos);

        if (switchId != 0L && switchId != this.lastItemSwitchId) {
            this.lastItemSwitchId = switchId;
            this.itemSwitchPending = true;
            this.itemSwitchPendingNanos = nowNanos;
        }

        if (this.itemSwitchPending && (nowNanos - this.itemSwitchPendingNanos) > ITEM_SWITCH_PENDING_WINDOW_NANOS) {
            this.itemSwitchPending = false;
        }

        if (clampedRaw <= ITEM_SWITCH_ACTIVE_EPS) {
            this.itemSwitchArmed = true;
        } else if (this.itemSwitchPending || this.itemSwitchArmed) {
            this.itemSwitchPending = false;
            this.itemSwitchArmed = false;
            this.triggerItemPulse(currentAmp, durationMs, nowNanos);
            currentAmp = this.evaluateItemPulse(nowNanos);
        }

        this.itemPulseValue = currentAmp;
        return currentAmp;
    }

    private void triggerItemPulse(float startAmp, float durationMs, long nowNanos) {
        float clampedMs = CrosshairEasing.clamp(
                durationMs,
                CrosshairConfig.MIN_ITEM_SWITCH_DURATION_MS,
                CrosshairConfig.MAX_ITEM_SWITCH_DURATION_MS);
        this.itemPulseActive = true;
        this.itemPulseStartNanos = nowNanos;
        this.itemPulseDurationNanos = Math.max(1L, (long) (clampedMs * 1_000_000.0f));
        this.itemPulseStartAmp = CrosshairEasing.clamp01(startAmp);
    }

    private float evaluateItemPulse(long nowNanos) {
        if (!this.itemPulseActive) {
            return 0.0f;
        }
        float u = CrosshairEasing.progressNanos(this.itemPulseStartNanos, this.itemPulseDurationNanos, nowNanos);
        if (u >= 1.0f) {
            this.itemPulseActive = false;
            return 0.0f;
        }
        if (u < ITEM_SWITCH_DROP_RATIO) {
            float t = u / ITEM_SWITCH_DROP_RATIO;
            float easeOut = CrosshairEasing.sinInterp(t, 0.0, 0.5 * Math.PI);
            return CrosshairEasing.lerp(this.itemPulseStartAmp, 1.0f, easeOut);
        }
        float returnT = (u - ITEM_SWITCH_DROP_RATIO) / (1.0f - ITEM_SWITCH_DROP_RATIO);
        return CrosshairEasing.smoothstepDecay(returnT);
    }

    public void resetItemSwitch() {
        this.itemSwitchPending = false;
        this.itemPulseActive = false;
        this.itemPulseValue = 0.0f;
    }

    public boolean isItemSwitchActive() {
        return this.itemPulseActive && this.itemPulseValue > 0.0f;
    }

    public void recordAttack(float damage, boolean crit, long swingId, long inputSwingId, long nowNanos) {
        boolean quickHit = !crit && damage > 0.01f && inputSwingId != 0L;
        boolean critFinished = !this.isCrit || (nowNanos - this.attackAnimStartNanos) > CRIT_ANIM_NANOS;
        if (crit || critFinished) {
            this.attackDamage = Math.min(1.0f, damage);
            this.attackAnimStartNanos = nowNanos;
            this.attackAnimDurationNanos = crit ? CRIT_ANIM_NANOS : quickHit ? QUICK_HIT_ANIM_NANOS : ATTACK_ANIM_NANOS;
            this.hitSwingId = quickHit ? swingId : 0L;
            this.hitInputSwingId = quickHit ? inputSwingId : 0L;
            float r = (float) Math.random();
            this.attackAnimDegree = r * (MAX_ATTACK_DEGREES - MIN_ATTACK_DEGREES) + MIN_ATTACK_DEGREES;
            this.attackAnimScale = r * (MAX_ATTACK_SCALE - MIN_ATTACK_SCALE) + MIN_ATTACK_SCALE;
            this.isCrit = crit;
            this.critDir = -this.critDir;
        }
    }

    public boolean isAttackActive(long nowNanos) {
        return this.attackAnimStartNanos != 0L && (nowNanos - this.attackAnimStartNanos) < this.attackAnimDurationNanos;
    }

    public boolean isQuickHit() {
        return this.attackAnimDurationNanos == QUICK_HIT_ANIM_NANOS;
    }

    public boolean hasHitSwing() {
        return this.hitInputSwingId != 0L;
    }

    public float filterHitSwing(float progress, long swingId) {
        if (swingId != 0L && (swingId == this.hitSwingId || swingId == this.hitInputSwingId)) {
            // The hit already animated this swing; don't reintroduce its generic scale tail.
            return 1.0f;
        }
        this.hitSwingId = this.hitInputSwingId = 0L;
        return progress;
    }

    public float smoothDepth(float rawDepth, float dt) {
        float clamped = CrosshairEasing.clamp(rawDepth, MIN_DEPTH, MAX_DEPTH);
        if (!this.depthInitialized) {
            this.smoothedDepth = clamped;
            this.depthInitialized = true;
            return clamped;
        }
        if (this.smoothedDepth == clamped) {
            return clamped;
        }
        // Damp in reciprocal space so near-to-far transitions feel visually linear
        float curInv = 1.0f / this.smoothedDepth;
        float tgtInv = 1.0f / clamped;
        float nextInv = CrosshairEasing.damp(curInv, tgtInv, 26.0f, dt);
        this.smoothedDepth = CrosshairEasing.clamp(1.0f / Math.max(nextInv, 1.0e-4f), MIN_DEPTH, MAX_DEPTH);
        return this.smoothedDepth;
    }

    public float smoothAim(float targetAim, float dt) {
        this.smoothedAim = CrosshairEasing.damp(this.smoothedAim, targetAim, 24.0f, dt);
        return this.smoothedAim;
    }

    public float smoothSneak(float targetSneak, float dt) {
        this.smoothedSneak = CrosshairEasing.damp(this.smoothedSneak, targetSneak, 30.0f, dt);
        return this.smoothedSneak;
    }

    public void resetDepth() {
        this.depthInitialized = false;
    }

    public boolean isCrit() {
        return this.isCrit;
    }

    public int getCritDir() {
        return this.critDir;
    }

    public long getAttackAnimStartNanos() {
        return this.attackAnimStartNanos;
    }

    public long getAttackAnimDurationNanos() {
        return this.attackAnimDurationNanos;
    }

    public float getAttackAnimDegree() {
        return this.attackAnimDegree;
    }

    public float getAttackAnimScale() {
        return this.attackAnimScale;
    }

    public float getAttackDamage() {
        return this.attackDamage;
    }
}
