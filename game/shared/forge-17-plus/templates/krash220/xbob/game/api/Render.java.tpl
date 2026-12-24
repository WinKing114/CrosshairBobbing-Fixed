package krash220.xbob.game.api;

<% if (mc <= 200) { %>
import com.tacz.guns.client.event.CameraSetupEvent;
<% } %>
import krash220.xbob.game.api.math.MatrixStack;
<% if (mc <= 200) { %>
import krash220.xbob.game.api.mod.TacZ;
<% } %>
import krash220.xbob.mixin.GameRendererAccessor;
import mirsario.cameraoverhaul.core.callbacks.ModifyCameraTransformCallback;
import mirsario.cameraoverhaul.core.structures.Transform;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
<% if (mc == 170) { %>
import net.minecraftforge.client.event.EntityViewRenderEvent;
<% } else if (mc in [190, 193, 200]) { %>
import net.minecraftforge.client.event.ViewportEvent;
<% } %>

public class Render {

    public static int getScaledWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public static int getScaledHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

<% if (mc == 170) { %>
    @SuppressWarnings("resource")
<% } %>
    public static int getBlitOffset() {
<% if (mc == 170) { %>
        return Minecraft.getInstance().gui.getBlitOffset();
<% } else { %>
        return 0;
<% } %>
    }

    public static boolean isDebugCrosshair() {
        Minecraft mc = Minecraft.getInstance();

<% if (mc == 170) { %>
        return mc.options.hideGui || mc.options.renderDebug && (mc.player == null || !mc.player.isReducedDebugInfo()) && !mc.options.reducedDebugInfo;
<% } else if (mc in [190, 193, 200]) { %>
        return mc.options.hideGui || mc.options.renderDebug && (mc.player == null || !mc.player.isReducedDebugInfo()) && !mc.options.reducedDebugInfo().get();
<% } else { %>
        return mc.options.hideGui || mc.gui.getDebugOverlay().showDebugScreen() && (mc.player == null || !mc.player.isReducedDebugInfo()) && !mc.options.reducedDebugInfo().get();
<% } %>
    }

    public static void bobView(MatrixStack mat, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();

        ((GameRendererAccessor) mc.gameRenderer).bobHurt(mat.mat, partialTicks);
<% if (mc == 170) { %>
        if (mc.options.bobView) {
<% } else { %>
        if (mc.options.bobView().get().booleanValue()) {
<% } %>
            ((GameRendererAccessor) mc.gameRenderer).bobView(mat.mat, partialTicks);
        }
    }

    private static Boolean coh = null;

    public static void modCamera(MatrixStack mat) {
<% if (mc <= 200) { %>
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

<% if (mc <= 200) { %>
                rotX += t.eulerRot.x;
                rotY += t.eulerRot.y;
                rotZ += t.eulerRot.z;
<% } else { %>
                mat.rotate((float) t.eulerRot.z, 0, 0, 1);
                mat.rotate((float) t.eulerRot.x, 1, 0, 0);
                mat.rotate((float) t.eulerRot.y, 0, 1, 0);
<% } %>
            } catch (LinkageError | RuntimeException e) {
                // 相机模组版本不匹配时禁用联动，避免 NoSuchFieldError / NoSuchMethodError 崩溃
                coh = false;
            }
        }
<% if (mc <= 200) { %>

        if (TacZ.loaded()) {
            try {
                Minecraft mc = Minecraft.getInstance();
<% if (mc == 170) { %>
                EntityViewRenderEvent.CameraSetup event = new EntityViewRenderEvent.CameraSetup(mc.gameRenderer, mc.gameRenderer.getMainCamera(), mc.getFrameTime(), 0F, 0F, 0F);
<% } else { %>
                ViewportEvent.ComputeCameraAngles event = new ViewportEvent.ComputeCameraAngles(mc.gameRenderer, mc.gameRenderer.getMainCamera(), mc.getPartialTick(), 0F, 0F, 0F);
<% } %>
                CameraSetupEvent.applyLevelCameraAnimation(event);

                rotX += event.getPitch();
                rotY += event.getYaw();
                rotZ += event.getRoll();
            } catch (LinkageError | RuntimeException e) {
                TacZ.disable();
            }
        }

        if (rotZ != 0.0) mat.rotate((float) rotZ, 0, 0, 1);
        if (rotX != 0.0) mat.rotate((float) rotX, 1, 0, 0);
        if (rotY != 0.0) mat.rotate((float) rotY, 0, 1, 0);
<% } %>
    }

    public static void updateCameraMatrix(MatrixStack mat, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();

<% if (mc == 170) { %>
        mat.mat.last().pose().multiply(mc.gameRenderer.getProjectionMatrix(((GameRendererAccessor) mc.gameRenderer).getFov(mc.gameRenderer.getMainCamera(), partialTicks, true)));
<% } else { %>
        mat.mat.mulPoseMatrix(mc.gameRenderer.getProjectionMatrix(((GameRendererAccessor) mc.gameRenderer).getFov(mc.gameRenderer.getMainCamera(), partialTicks, true)));
<% } %>
    }

    @SuppressWarnings("resource")
    public static float getReachDistance() {
        return Minecraft.getInstance().gameMode.getPickRange();
    }

    public static void distortion(MatrixStack mat, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

<% if (mc == 170) { %>
        float f = Mth.lerp(partialTicks, mc.player.oPortalTime, mc.player.portalTime) * mc.options.screenEffectScale * mc.options.screenEffectScale;
<% } else if (mc in [190, 193]) { %>
        float g = mc.options.screenEffectScale().get().floatValue();
        float f = Mth.lerp(partialTicks, mc.player.oPortalTime, mc.player.portalTime) * g * g;
<% } else { %>
        float g = mc.options.screenEffectScale().get().floatValue();
        float f = Mth.lerp(partialTicks, mc.player.oSpinningEffectIntensity, mc.player.spinningEffectIntensity) * g * g;
<% } %>
        if (f > 0.0F) {
           int i = mc.player.hasEffect(MobEffects.CONFUSION) ? 7 : 20;
           float f1 = 5.0F / (f * f + 5.0F) - f * 0.04F;
           f1 = f1 * f1;
           mat.rotate((((GameRendererAccessor) mc.gameRenderer).getTick() + partialTicks) * i, 0.0F, Mth.SQRT_OF_TWO / 2.0F, Mth.SQRT_OF_TWO / 2.0F);
           mat.scale(1.0F / f1, 1.0F, 1.0F);
           float f2 = -(((GameRendererAccessor) mc.gameRenderer).getTick() + partialTicks) * i;
           mat.rotate(f2, 0.0F, Mth.SQRT_OF_TWO / 2.0F, Mth.SQRT_OF_TWO / 2.0F);
        }
    }

    public static float getCenterDepth(float maxDepth) {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = mc.getCameraEntity();
        if (entity == null || mc.level == null) {
            return maxDepth;
        }

        float partialTicks = mc.getFrameTime();
        Vec3 eye = entity.getEyePosition(partialTicks);
        Vec3 view = entity.getViewVector(partialTicks);
        Vec3 end = eye.add(view.x * maxDepth, view.y * maxDepth, view.z * maxDepth);
        // The interaction pick can hit glass outlines or entities that do not stop the visual ray.
        HitResult result = mc.level.clip(new ClipContext(eye, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
        return result.getType() != HitResult.Type.MISS ? (float) result.getLocation().distanceTo(eye) : maxDepth;
    }
}
