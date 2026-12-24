package krash220.xbob.game.api.bus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import krash220.xbob.game.api.math.MatrixStack;
<% if (mc == 170) { %>
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
<% } else { %>
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
<% } %>
import net.minecraftforge.common.MinecraftForge;
<% if (mc <= 193) { %>
import net.minecraftforge.eventbus.api.EventPriority;
<% } %>
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class GuiBus {

    private static boolean registered = false;
<% if (mc >= 200) { %>
    /** True between the crosshair push and pop, including early-return paths. */
    private static boolean active = false;
<% } %>

    private static List<BiConsumer<MatrixStack, Float>> pre = new ArrayList<>();
    private static List<BiConsumer<MatrixStack, Float>> post = new ArrayList<>();

    public static void registerRenderCrosshair(BiConsumer<MatrixStack, Float> pre, BiConsumer<MatrixStack, Float> post) {
        if (!registered) {
            MinecraftForge.EVENT_BUS.register(GuiBus.class);
            registered = true;
        }

        GuiBus.pre.add(pre);
        GuiBus.post.add(post);
    }

<% if (mc >= 200) { %>
    /** 由 CrosshairRenderMixin 在 renderCrosshair 方法入口调用；同帧已激活时忽略，避免双重变换。 */
<% } %>
    public static void doPre(MatrixStack mat, float partialTicks) {
<% if (mc >= 200) { %>
        if (active) {
            return;
        }

        active = true;

<% } %>
        for (BiConsumer<MatrixStack, Float> handler : pre) {
            handler.accept(mat, partialTicks);
        }
    }

<% if (mc >= 200) { %>
    /** 由 CrosshairRenderMixin 在 renderCrosshair 的每个 return 前调用；严格与 doPre 配对恢复矩阵。 */
<% } %>
    public static void doPost(MatrixStack mat, float partialTicks) {
<% if (mc >= 200) { %>
        if (!active) {
            return;
        }

        active = false;

<% } %>
        for (BiConsumer<MatrixStack, Float> handler : post) {
            handler.accept(mat, partialTicks);
        }
    }

<% if (mc >= 200) { %>
    /** Restore the transform at the end of the layer if the return hook was skipped. */
    public static void finishFrame(MatrixStack mat, float partialTicks) {
        if (!active) {
            return;
        }

        active = false;

        for (BiConsumer<MatrixStack, Float> handler : post) {
            handler.accept(mat, partialTicks);
        }
    }

<% if (mc == 200) { %>
    private static final MatrixStack REUSED_STACK = new MatrixStack(null);

    public static MatrixStack wrapPose(com.mojang.blaze3d.vertex.PoseStack pose) {
        return REUSED_STACK.rebind(pose);
    }

<% } %>
    @SubscribeEvent
    public static void post(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type()) {
<% if (mc == 200) { %>
            finishFrame(wrapPose(event.getGuiGraphics().pose()), event.getPartialTick());
<% } else { %>
            finishFrame(new MatrixStack(event.getGuiGraphics().pose()), event.getPartialTick());
<% } %>
        }
    }
<% } else { %>
    @SubscribeEvent(priority = EventPriority.LOWEST)
<% if (mc == 170) { %>
    public static void pre(RenderGameOverlayEvent.PreLayer event) {
        if (event.getOverlay() == ForgeIngameGui.CROSSHAIR_ELEMENT && !event.isCanceled()) {
            MatrixStack mat = new MatrixStack(event.getMatrixStack());
<% } else { %>
    public static void pre(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type() && !event.isCanceled()) {
            MatrixStack mat = new MatrixStack(event.getPoseStack());
<% } %>
            for (BiConsumer<MatrixStack, Float> handler : pre) {
                handler.accept(mat, event.getPartialTick${mc == 170 ? 's' : ''}());
            }
        }
    }

    @SubscribeEvent
<% if (mc == 170) { %>
    public static void post(RenderGameOverlayEvent.PostLayer event) {
        if (event.getOverlay() == ForgeIngameGui.CROSSHAIR_ELEMENT) {
            MatrixStack mat = new MatrixStack(event.getMatrixStack());
<% } else { %>
    public static void post(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type()) {
            MatrixStack mat = new MatrixStack(event.getPoseStack());
<% } %>
            for (BiConsumer<MatrixStack, Float> handler : post) {
                handler.accept(mat, event.getPartialTick${mc == 170 ? 's' : ''}());
            }
        }
    }
<% } %>
}
