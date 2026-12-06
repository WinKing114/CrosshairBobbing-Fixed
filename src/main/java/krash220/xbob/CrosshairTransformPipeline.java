package krash220.xbob;

import krash220.xbob.game.api.Player;
import krash220.xbob.game.api.Player.ItemType;
import krash220.xbob.game.api.Render;
import krash220.xbob.game.api.math.MatrixStack;

/**
 * Crosshair transform pipeline with reusable projection buffers.
 */
public final class CrosshairTransformPipeline {

    private static final float PROJECTION_NOISE = 1.0e-6f;

    private final MatrixStack cameraMatrix = new MatrixStack();
    private final float[] posScratch = new float[4];
    private final float[] rotScratch = new float[4];
    private final float[] itemBaseScratch = new float[4];
    private final float[] itemShiftedScratch = new float[4];
    private final float[] itemDeltaScratch = new float[2];
    private final CrosshairAnimationState state;

    public CrosshairTransformPipeline(CrosshairAnimationState state) {
        this.state = state;
    }

    public void preRenderCrosshair(MatrixStack mat, float partialTicks) {
        mat.push();

        if (Render.isDebugCrosshair()) {
            this.state.resetDepth();
            this.state.resetItemSwitch();
            return;
        }

        long nowNanos = System.nanoTime();
        float dt = this.state.beginFrame(nowNanos);

        this.cameraMatrix.identity();
        Render.updateCameraMatrix(this.cameraMatrix, partialTicks);

        if (CrosshairConfig.isEnabled(CrosshairConfig.BOB)) {
            Render.bobView(this.cameraMatrix, partialTicks);
            Render.distortion(this.cameraMatrix, partialTicks);
            Render.modCamera(this.cameraMatrix);
        }

        // Option A: trigger a short, attack-cooldown-decoupled pulse on item switch,
        // then project the item channel separately with its own depth floor and NDC soft cap.
        boolean itemEnabled = CrosshairConfig.isEnabled(CrosshairConfig.ITEM);
        float rawItem = itemEnabled ? 1.0f - Player.changeItemProgress(partialTicks) : 0.0f;
        long itemSwitchId = itemEnabled ? Player.itemSwitchId() : 0L;
        float itemPulse = this.state.updateItemSwitch(
                rawItem, itemSwitchId, itemEnabled, CrosshairConfig.getItemSwitchDurationMs(), nowNanos);
        float itemStrength = itemEnabled ? CrosshairConfig.getItemSwitchStrength() : 0.0f;
        float itemMaxNdc = itemEnabled ? CrosshairConfig.getItemSwitchMaxNdc() : 0.0f;
        boolean hasItemOffset = itemPulse > 0.0f && itemStrength > 0.0f && itemMaxNdc > 0.0f;

        float dist = 0.0f;
        boolean haveDepth = false;
        if (!hasItemOffset && this.projectWithoutDepth()) {
            this.state.resetDepth();
        } else {
            dist = this.state.smoothDepth(Render.getCenterDepth(CrosshairAnimationState.MAX_DEPTH), dt);
            haveDepth = true;
            this.cameraMatrix.transformPoint(0.0f, 0.0f, -dist, 1.0f, this.posScratch);
            this.cameraMatrix.transformPoint(0.0f, 1.0f, -dist, 1.0f, this.rotScratch);
        }

        float invPosW = this.posScratch[3] != 0.0f ? 1.0f / this.posScratch[3] : 1.0f;
        float invRotW = this.rotScratch[3] != 0.0f ? 1.0f / this.rotScratch[3] : 1.0f;

        float offsetX = this.posScratch[0] * invPosW;
        float offsetY = this.posScratch[1] * invPosW;
        float rotOffX = this.rotScratch[0] * invRotW - offsetX;
        float rotOffY = this.rotScratch[1] * invRotW - offsetY;

        float angle = (float) Math.toDegrees(Math.atan2(rotOffX, rotOffY));

        if (hasItemOffset && haveDepth && CrosshairItemSwitchMath.computeItemSwitchNdcOffset(
                this.cameraMatrix,
                dist,
                itemPulse,
                itemStrength,
                CrosshairConfig.getItemSwitchMinDepth(),
                itemMaxNdc,
                CrosshairConfig.getItemSwitchHorizontalScale(),
                this.itemBaseScratch,
                this.itemShiftedScratch,
                this.itemDeltaScratch)) {
            offsetX += this.itemDeltaScratch[0];
            offsetY += this.itemDeltaScratch[1];
        }

        boolean attack = CrosshairConfig.isEnabled(CrosshairConfig.ATK);
        boolean attacking = attack && this.state.isAttackActive(nowNanos);
        float swing = attack && !attacking ? Player.swingProgress(partialTicks) : 1.0f;
        if (attack && !attacking && this.state.hasHitSwing()) {
            swing = this.state.filterHitSwing(swing, swing < 1.0f ? Player.swingId(false) : 0L);
        }
        float scale = swing < 1.0f ? 1.0f + CrosshairEasing.sinInterp(swing, 0.5 * Math.PI, Math.PI) * 0.2f : 1.0f;

        if (CrosshairConfig.isEnabled(CrosshairConfig.SPEAR)) {
            float spin = Player.spinProgress(partialTicks);
            if (spin != 0.0f) {
                angle += CrosshairEasing.sinInterp(spin, 0.0, 0.5 * Math.PI) * -720.0f;
            }
        }

        if (CrosshairConfig.isEnabled(CrosshairConfig.SNEAK)) {
            float sneak = this.state.smoothSneak(Player.sneakProgress(partialTicks), dt);
            angle += -sneak * 70.0f;
        } else {
            this.state.smoothSneak(0.0f, dt);
        }

        ItemType using = Player.getUsingType();
        float usingProgress = using == ItemType.NONE ? 1.0f : Player.usingItemProgress(partialTicks);

        if (using == ItemType.EATING && CrosshairConfig.isEnabled(CrosshairConfig.EAT)) {
            if (usingProgress < 0.2f) {
                angle += CrosshairEasing.sinInterp(Math.min(1.0, usingProgress * 10.0), 0.0, 0.5 * Math.PI) * 135.0f;
            } else if (usingProgress < 0.9f) {
                angle += CrosshairEasing.sinInterp((usingProgress - 0.2) / 0.7, 0.0, 6.0 * Math.PI) * -30.0f + 45.0f;
            } else {
                angle += CrosshairEasing.sinInterp(Math.min(1.0, (usingProgress - 0.9) * 10.0), 0.0, 0.5 * Math.PI) * -135.0f + 45.0f;
            }
        } else if (using == ItemType.CROSSBOW && CrosshairConfig.isEnabled(CrosshairConfig.XBOW)) {
            if (usingProgress < 0.9f) {
                angle += (usingProgress / 0.9f) * 360.0f;
            } else {
                angle += CrosshairEasing.sinInterp(Math.min(1.0, (usingProgress - 0.9) * 10.0), 0.0, 0.5 * Math.PI) * -180.0f + 180.0f;
            }
        }

        float targetAim = 0.0f;
        if (using == ItemType.CROSSBOW && CrosshairConfig.isEnabled(CrosshairConfig.XBOW)) {
            if (usingProgress < 0.9f) {
                scale *= CrosshairEasing.fractInterp(1.0 - usingProgress / 0.9, 0.0, 5.0) * 0.8f + 1.0f;
            }
        } else if ((using == ItemType.BOW || using == ItemType.SPEAR) && CrosshairConfig.isEnabled(CrosshairConfig.AIM)) {
            targetAim = CrosshairEasing.sinInterp(usingProgress, 0.0, 0.5 * Math.PI);
        }

        float aim = this.state.smoothAim(targetAim, dt);
        scale *= aim * 0.5f + 1.0f;
        float scaleBow = 1.0f - aim * 0.6f;

        if (attacking) {
            float x = CrosshairEasing.progressNanos(
                this.state.getAttackAnimStartNanos(), this.state.getAttackAnimDurationNanos(), nowNanos
            );
            if (this.state.isCrit()) {
                angle += CrosshairEasing.sinInterp(x, 0.0, 0.5 * Math.PI) * 360.0f * this.state.getCritDir();
                scale *= CrosshairEasing.sinInterp(x, 0.0, Math.PI) * (CrosshairAnimationState.CRIT_SCALE - 1.0f) + 1.0f;
            } else {
                float dmg = this.state.getAttackDamage();
                if (dmg > 0.01f) {
                    // Keep the original kick at x=0, but ease to rest without a hard stop.
                    float decay = this.state.isQuickHit() ? (1.0f - x) * (1.0f - x) * (1.0f + 2.0f * x)
                        : CrosshairEasing.sinInterp(x, 0.5 * Math.PI, Math.PI);
                    float impact = decay * dmg;
                    angle += impact * this.state.getAttackAnimDegree();
                    scale *= impact * (this.state.getAttackAnimScale() - 1.0f) + 1.0f;
                } else {
                    offsetX += CrosshairEasing.sinInterp(x, 0.0, 4.0 * Math.PI) * 0.01f;
                }
            }
        }

        boolean offset = offsetX != 0.0f || offsetY != 0.0f;
        if (!offset && angle == 0.0f && scale == 1.0f && scaleBow == 1.0f) {
            return;
        }

        float halfWidth = Render.getScaledWidth() * 0.5f;
        float halfHeight = Render.getScaledHeight() * 0.5f;
        mat.translate(halfWidth, halfHeight, 0.0);
        if (offset) {
            mat.translate(offsetX * halfWidth, -offsetY * halfHeight, 0.0);
        }
        if (angle != 0.0f) {
            mat.rotate(angle, 0.0f, 0.0f, 1.0f);
        }
        if (scale != 1.0f) {
            mat.scale(scale, scale, scale);
        }
        if (scaleBow != 1.0f) {
            mat.scale(1.0f, scaleBow, 1.0f);
        }
        mat.translate(-halfWidth, -halfHeight, 0.0);
    }

    private boolean projectWithoutDepth() {
        // With no X/Y/W translation and no Y-to-W term, depth cancels out of the
        // projected center and only changes the length (not angle) of the up vector.
        this.cameraMatrix.transformPoint(0.0f, 0.0f, 0.0f, 1.0f, this.posScratch);
        float tx = Math.abs(this.posScratch[0]);
        float ty = Math.abs(this.posScratch[1]);
        float tw = Math.abs(this.posScratch[3]);
        if (!(tx <= PROJECTION_NOISE && ty <= PROJECTION_NOISE && tw <= PROJECTION_NOISE)) {
            return false;
        }
        this.cameraMatrix.transformPoint(0.0f, 1.0f, 0.0f, 0.0f, this.rotScratch);
        float uw = Math.abs(this.rotScratch[3]);
        if (!(uw <= PROJECTION_NOISE)) {
            return false;
        }
        this.cameraMatrix.transformPoint(0.0f, 0.0f, -1.0f, 0.0f, this.posScratch);
        float fw = this.posScratch[3];
        if (!(fw > 0.0f)) {
            return false;
        }
        if ((tx != 0.0f || ty != 0.0f || tw != 0.0f || uw != 0.0f) && !this.onlyProjectionNoise(fw)) {
            return false;
        }
        this.rotScratch[0] += this.posScratch[0];
        this.rotScratch[1] += this.posScratch[1];
        this.rotScratch[3] = fw;
        return true;
    }

    private boolean onlyProjectionNoise(float fw) {
        // Walking bob can decay to a tiny nonzero tail. Ignore that tail only on
        // well-conditioned projections: < 0.000009 NDC shift even at depth 0.5.
        return fw >= 0.5f
            && Math.abs(this.posScratch[0]) <= fw && Math.abs(this.posScratch[1]) <= fw
            && Math.max(Math.abs(this.rotScratch[0]), Math.abs(this.rotScratch[1])) >= fw * 0.1f;
    }

    public void postRenderCrosshair(MatrixStack mat, float partialTicks) {
        mat.pop();
    }
}
