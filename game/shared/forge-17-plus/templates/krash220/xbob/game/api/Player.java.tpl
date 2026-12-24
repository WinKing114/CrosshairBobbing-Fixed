package krash220.xbob.game.api;

<% if (mc <= 200) { %>
import com.tacz.guns.api.item.IGun;
import krash220.xbob.game.api.mod.TacZ;
<% } %>
import krash220.xbob.mixin.CameraAccessor;
import krash220.xbob.mixin.ItemInHandRendererAccessor;
import krash220.xbob.mixin.LivingEntityAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;

public class Player {

    private static Pose lastPose;
<% if (mc != 200) { %>
    private static float lastHandHeight;
<% } else { %>
    private static float lastHandHeight = 1F;
<% } %>
    private static int lastSlot = -1;
    private static int lastSwitchSlot = -1;
    private static Object lastSwitchItem;
    private static long itemSwitchCount = 0L;

    public static float spinProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null && mc.player.isAutoSpinAttack()) {
            return Mth.clamp((20 - ((LivingEntityAccessor) mc.player).getAutoSpinAttackTicks() + partialTicks) / 20.0f, 0.0f, 1.0f);
        }

        return 0.0f;
    }

    public static float sneakProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();

        if (camera.getEntity() != null) {
            Entity entity = camera.getEntity();
<% if (mc <= 200) { %>

            if (TacZ.loaded() && mc.player != null) {
                try {
                    if (IGun.mainhandHoldGun(mc.player)) {
                        return 0.0f;
                    }
                } catch (LinkageError | RuntimeException e) {
                    TacZ.disable();
                }
            }

<% } %>
            Pose pose = entity.getPose();

            if (pose != Pose.STANDING) {
                lastPose = pose;
            }

            if (entity.getPose() == Pose.STANDING && lastPose == Pose.CROUCHING || entity.getPose() == Pose.CROUCHING) {
                float standing = entity.getEyeHeight(Pose.STANDING);
                float crouching = entity.getEyeHeight(Pose.CROUCHING);

                float eyeHeight = ((CameraAccessor) camera).getEyeHeight();
                float eyeHeightOld = ((CameraAccessor) camera).getEyeHeightOld();

                return (Mth.lerp(partialTicks, eyeHeightOld, eyeHeight) - standing) / (crouching - standing);
            }
        }

        return 0.0f;
    }

    public static float swingProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.getEntity() == player && player.swinging) {
            return player.getAttackAnim(partialTicks);
        }

        return 1.0f;
    }

    public static long swingId(boolean forAttackInput) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.gameRenderer.getMainCamera().getEntity() != player || (!forAttackInput && !player.swinging)) {
            return 0L;
        }
        // Damage can arrive before swing() sets swingTime to -1 in this same input tick.
        int startTick = forAttackInput ? player.tickCount + 1 : player.tickCount - player.swingTime;
        return ((long) player.getId() << 32) | Integer.toUnsignedLong(startTick);
    }

    public static float usingItemProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.getEntity() == player && player.isUsingItem()) {
            ItemStack item = player.getUseItem();
            float f = item.getUseDuration() - (player.getUseItemRemainingTicks() - partialTicks + 1.0f);

            if (item.getUseAnimation() == UseAnim.BOW) {
                return Math.min(f / 20f, 1.0f);
            } else if (item.getUseAnimation() == UseAnim.SPEAR) {
                return Math.min(f / 10f, 1.0f);
            } else {
                return f / item.getUseDuration();
            }
        }

        return 1.0f;
    }

    public static float getItemShake(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.getEntity() == player && player.isUsingItem()) {
            ItemStack item = player.getUseItem();
            float f = item.getUseDuration() - (player.getUseItemRemainingTicks() - partialTicks + 1.0f);
            float f0 = 0.1f;

            if (item.getUseAnimation() == UseAnim.CROSSBOW && !CrossbowItem.isCharged(item) && player.getUseItemRemainingTicks() > 0) {
                f0 = Math.min(f / CrossbowItem.getChargeDuration(item), 1.0f);
            } else if (item.getUseAnimation() == UseAnim.BOW) {
                f0 = f / 20.0f;
                f0 = (f0 * f0 + f0 * 2.0f) / 3.0f;
                f0 = Math.min(f0, 1.0f);
            } else if (item.getUseAnimation() == UseAnim.SPEAR) {
                f0 = Math.min(f / 10.0f, 1.0f);
            } else {
                return 0.0f;
            }

            return Mth.sin((f - 0.1f) * 1.3f) * (f0 - 0.1f);
        }

        return 0.0f;
    }

    public static ItemType getUsingType() {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.getEntity() == player && player.isUsingItem()) {
            ItemStack item = player.getUseItem();

            switch (item.getUseAnimation()) {
            case EAT:
            case DRINK:
                return ItemType.EATING;
            case BOW:
                return ItemType.BOW;
            case SPEAR:
                return ItemType.SPEAR;
            default:
                break;
            }

            if (item.getItem() == Items.CROSSBOW && !CrossbowItem.isCharged(item)) {
                return ItemType.CROSSBOW;
            }
        }

        return ItemType.NONE;
    }

    public static float changeItemProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        ItemInHandRenderer fp = mc.gameRenderer.itemInHandRenderer;
        ItemInHandRendererAccessor accessor = (ItemInHandRendererAccessor) fp;
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.getEntity() == player && !player.isHandsBusy() && !player.isUsingItem() && !player.swinging) {
<% if (mc <= 200) { %>
            boolean holdingTacZGun = false;
            if (TacZ.loaded()) {
                try {
                    holdingTacZGun = IGun.mainhandHoldGun(player) || accessor.getMainHandItem().getItem() instanceof IGun;
                } catch (LinkageError | RuntimeException e) {
                    TacZ.disable();
                }
            }
            if (!holdingTacZGun) {
<% } %>
                float height = (accessor.getMainHandHeight() - accessor.getPrevMainHandHeight()) * partialTicks + accessor.getPrevMainHandHeight();
                int currentSlot = player.getInventory().selected;
                Object currentItem = player.getMainHandItem().getItem();
                if (lastSwitchSlot == -1) {
                    lastSwitchSlot = currentSlot;
                    lastSwitchItem = currentItem;
                } else if (currentSlot != lastSwitchSlot || currentItem != lastSwitchItem) {
                    lastSwitchSlot = currentSlot;
                    lastSwitchItem = currentItem;
                    itemSwitchCount++;
                }

                if (player.getMainHandItem().getItem() == accessor.getMainHandItem().getItem() && lastSlot == player.getInventory().selected) {
                    lastHandHeight = Math.max(lastHandHeight, height);

                    return lastHandHeight;
                } else {
                    lastSlot = player.getInventory().selected;
                    lastHandHeight = 0.0f;

                    return height;
                }
<% if (mc <= 200) { %>
            }
<% } %>
        }

        lastHandHeight = 1.0f;
        return 1.0f;
    }

    public static long itemSwitchId() {
        return itemSwitchCount;
    }

    public enum ItemType {
        NONE,
        EATING,
        BOW,
        SPEAR,
        CROSSBOW
    }
}
