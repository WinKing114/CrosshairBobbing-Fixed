package krash220.xbob.game.api;

import krash220.xbob.game.api.math.MatrixStack;
import krash220.xbob.mixin.GameRendererAccessor;
import mirsario.cameraoverhaul.core.callbacks.ModifyCameraTransformCallback;
import mirsario.cameraoverhaul.core.structures.Transform;
import net.minecraft.client.MinecraftClient;
<% if (mc != 200) { %>
import net.minecraft.client.option.Perspective;
<% } %>
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class Render {

    public static int getScaledWidth() {
        return MinecraftClient.getInstance().getWindow().getScaledWidth();
    }

    public static int getScaledHeight() {
        return MinecraftClient.getInstance().getWindow().getScaledHeight();
    }

<% if (mc <= 170) { %>
    @SuppressWarnings("resource")
<% } %>
    public static int getBlitOffset() {
<% if (mc <= 170) { %>
        return MinecraftClient.getInstance().inGameHud.getZOffset();
<% } else { %>
        return 0;
<% } %>
    }

    public static boolean isDebugCrosshair() {
        MinecraftClient mc = MinecraftClient.getInstance();

<% if (mc <= 170) { %>
        return mc.options.hudHidden || mc.options.debugEnabled && (mc.player == null || !mc.player.hasReducedDebugInfo()) && !mc.options.reducedDebugInfo;
<% } else if (mc in [190, 193, 200]) { %>
        return mc.options.hudHidden || mc.options.debugEnabled && (mc.player == null || !mc.player.hasReducedDebugInfo()) && !mc.options.getReducedDebugInfo().getValue();
<% } else { %>
        return mc.options.hudHidden || mc.inGameHud.getDebugHud().shouldShowDebugHud() && (mc.player == null || !mc.player.hasReducedDebugInfo()) && !mc.options.getReducedDebugInfo().getValue();
<% } %>
    }

    public static void bobView(MatrixStack mat, float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();

<% if (mc <= 170) { %>
        ((GameRendererAccessor) mc.gameRenderer).bobViewWhenHurt(mat.mat, partialTicks);
        if (mc.options.bobView) {
<% } else if (mc in [190, 193]) { %>
        ((GameRendererAccessor) mc.gameRenderer).bobViewWhenHurt(mat.mat, partialTicks);
        if (mc.options.getBobView().getValue().booleanValue()) {
<% } else { %>
        ((GameRendererAccessor) mc.gameRenderer).tiltViewWhenHurt(mat.mat, partialTicks);
        if (mc.options.getBobView().getValue().booleanValue()) {
<% } %>
            ((GameRendererAccessor) mc.gameRenderer).bobView(mat.mat, partialTicks);
        }
    }

    private static Boolean coh = null;

    public static void modCamera(MatrixStack mat) {
<% if (mc == 200) { %>
        double rotX = 0;
        double rotY = 0;
        double rotZ = 0;

<% } %>
        if (coh == null) {
            try {
                Class.forName("mirsario.cameraoverhaul.core.callbacks.ModifyCameraTransformCallback");
                coh = true;
            } catch (ClassNotFoundException e) {
                coh = false;
            }
        }

        if (coh) {
            try {
                Transform t = ModifyCameraTransformCallback.EVENT.Invoker().ModifyCameraTransform(null, new Transform());

<% if (mc != 200) { %>
                mat.rotate((float) t.eulerRot.z, 0, 0, 1);
                mat.rotate((float) t.eulerRot.x, 1, 0, 0);
                mat.rotate((float) t.eulerRot.y, 0, 1, 0);
<% } else { %>
                rotX += t.eulerRot.x;
                rotY += t.eulerRot.y;
                rotZ += t.eulerRot.z;
<% } %>
            } catch (LinkageError | RuntimeException e) {
                // 相机模组版本不匹配时禁用联动，避免 NoSuchFieldError / NoSuchMethodError 崩溃
                coh = false;
            }
        }
<% if (mc == 200) { %>

        if (rotZ != 0.0) mat.rotate((float) rotZ, 0, 0, 1);
        if (rotX != 0.0) mat.rotate((float) rotX, 1, 0, 0);
        if (rotY != 0.0) mat.rotate((float) rotY, 0, 1, 0);
<% } %>
    }

    public static void updateCameraMatrix(MatrixStack mat, float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();

<% if (mc == 162) { %>
        mat.mat.peek().getModel().multiply(mc.gameRenderer.getBasicProjectionMatrix(mc.gameRenderer.getCamera(), partialTicks, true));
<% } else if (mc == 170) { %>
        mat.mat.peek().getModel().multiply(mc.gameRenderer.getBasicProjectionMatrix(((GameRendererAccessor) mc.gameRenderer).getFov(mc.gameRenderer.getCamera(), partialTicks, true)));
<% } else { %>
        mat.mat.multiplyPositionMatrix(mc.gameRenderer.getBasicProjectionMatrix(((GameRendererAccessor) mc.gameRenderer).getFov(mc.gameRenderer.getCamera(), partialTicks, true)));
<% } %>
    }

    @SuppressWarnings("resource")
    public static float getReachDistance() {
        return MinecraftClient.getInstance().interactionManager.getReachDistance();
    }

    public static void distortion(MatrixStack mat, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) {
            return;
        }

<% if (mc <= 170) { %>
        float f = MathHelper.lerp(tickDelta, mc.player.lastNauseaStrength, mc.player.nextNauseaStrength) * mc.options.distortionEffectScale * mc.options.distortionEffectScale;
<% } else if (mc in [190, 193]) { %>
        float g = mc.options.getDistortionEffectScale().getValue().floatValue();
        float f = MathHelper.lerp(tickDelta, mc.player.lastNauseaStrength, mc.player.nextNauseaStrength) * g * g;
<% } else { %>
        float g = mc.options.getDistortionEffectScale().getValue().floatValue();
        float f = MathHelper.lerp(tickDelta, mc.player.prevNauseaIntensity, mc.player.nauseaIntensity) * g * g;
<% } %>
        if (f > 0.0F) {
           int i = mc.player.hasStatusEffect(StatusEffects.NAUSEA) ? 7 : 20;
           float f1 = 5.0F / (f * f + 5.0F) - f * 0.04F;
           f1 = f1 * f1;
           mat.rotate((((GameRendererAccessor) mc.gameRenderer).getTicks() + tickDelta) * i, 0.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F);
           mat.scale(1.0F / f1, 1.0F, 1.0F);
           float f2 = -(((GameRendererAccessor) mc.gameRenderer).getTicks() + tickDelta) * i;
           mat.rotate(f2, 0.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F);
        }
    }

    public static float getCenterDepth(float maxDepth) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Entity entity = mc.getCameraEntity();
        if (entity == null || mc.world == null) {
            return maxDepth;
        }

        float partialTicks = mc.getTickDelta();
        Vec3d eye = entity.getCameraPosVec(partialTicks);
        Vec3d view = entity.getRotationVec(partialTicks);
        Vec3d end = eye.add(view.x * maxDepth, view.y * maxDepth, view.z * maxDepth);
        HitResult result = mc.world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, entity));
        return result.getType() != HitResult.Type.MISS ? (float) result.getPos().distanceTo(eye) : maxDepth;
    }
}
