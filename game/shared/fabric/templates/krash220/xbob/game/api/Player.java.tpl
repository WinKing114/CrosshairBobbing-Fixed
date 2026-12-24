package krash220.xbob.game.api;

import krash220.xbob.mixin.CameraAccessor;
import krash220.xbob.mixin.HeldItemRendererAccessor;
import krash220.xbob.mixin.LivingEntityAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;

public class Player {

    private static EntityPose lastPose;
    private static float lastHandHeight;
    private static int lastSlot = -1;
    private static int lastSwitchSlot = -1;
    private static Object lastSwitchItem;
    private static long itemSwitchCount = 0L;

    public static float spinProgress(float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null && mc.player.isUsingRiptide()) {
            return MathHelper.clamp((20 - ((LivingEntityAccessor) mc.player).getRiptideTicks() + partialTicks) / 20.0f, 0.0f, 1.0f);
        }

        return 0.0f;
    }

    public static float sneakProgress(float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Camera camera = mc.gameRenderer.getCamera();

        if (camera.getFocusedEntity() != null) {
            Entity entity = camera.getFocusedEntity();

            EntityPose pose = entity.getPose();

            if (pose != EntityPose.STANDING) {
                lastPose = pose;
            }

            if (entity.getPose() == EntityPose.STANDING && lastPose == EntityPose.CROUCHING || entity.getPose() == EntityPose.CROUCHING) {
                float standing = entity.getEyeHeight(EntityPose.STANDING);
                float crouching = entity.getEyeHeight(EntityPose.CROUCHING);

                float eyeHeight = ((CameraAccessor) camera).getCameraY();
                float eyeHeightOld = ((CameraAccessor) camera).getLastCameraY();

                return (MathHelper.lerp(partialTicks, eyeHeightOld, eyeHeight) - standing) / (crouching - standing);
            }
        }

        return 0.0f;
    }

    public static float swingProgress(float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Camera camera = mc.gameRenderer.getCamera();
        ClientPlayerEntity player = mc.player;

        if (player != null && camera.getFocusedEntity() == player && player.handSwinging) {
            return player.getHandSwingProgress(partialTicks);
        }

        return 1.0f;
    }

    public static long swingId(boolean forAttackInput) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.gameRenderer.getCamera().getFocusedEntity() != player || (!forAttackInput && !player.handSwinging)) {
            return 0L;
        }
        // Damage can arrive before swingHand() sets handSwingTicks to -1 in this same input tick.
        int startTick = forAttackInput ? player.age + 1 : player.age - player.handSwingTicks;
<% if (mc == 162) { %>
        return ((long) player.getEntityId() << 32) | Integer.toUnsignedLong(startTick);
<% } else { %>
        return ((long) player.getId() << 32) | Integer.toUnsignedLong(startTick);
<% } %>
    }

    public static float usingItemProgress(float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Camera camera = mc.gameRenderer.getCamera();
        ClientPlayerEntity player = mc.player;

        if (player != null && camera.getFocusedEntity() == player && player.isUsingItem()) {
            ItemStack item = player.getActiveItem();
            float f = item.getMaxUseTime() - (player.getItemUseTimeLeft() - partialTicks + 1.0f);

            if (item.getUseAction() == UseAction.BOW) {
                return Math.min(f / 20f, 1.0f);
            } else if (item.getUseAction() == UseAction.SPEAR) {
                return Math.min(f / 10f,  1.0f);
            } else {
                return f / item.getMaxUseTime();
            }
        }

        return 1.0f;
    }

    public static float getItemShake(float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Camera camera = mc.gameRenderer.getCamera();
        ClientPlayerEntity player = mc.player;

        if (player != null && camera.getFocusedEntity() == player && player.isUsingItem()) {
            ItemStack item = player.getActiveItem();
            float f = item.getMaxUseTime() - (player.getItemUseTimeLeft() - partialTicks + 1.0f);
            float f0 = 0.1f;

            if (item.getUseAction() == UseAction.CROSSBOW && !CrossbowItem.isCharged(item) && player.getItemUseTimeLeft() > 0) {
                f0 = Math.min(f / CrossbowItem.getPullTime(item), 1.0f);
            } else if (item.getUseAction() == UseAction.BOW) {
                f0 = f / 20.0f;
                f0 = (f0 * f0 + f0 * 2.0f) / 3.0f;
                f0 = Math.min(f0, 1.0f);
            } else if (item.getUseAction() == UseAction.SPEAR) {
                f0 = Math.min(f / 10.0f, 1.0f);
            } else {
                return 0.0f;
            }

            return MathHelper.sin((f - 0.1f) * 1.3f) * (f0 - 0.1f);
        }

        return 0.0f;
    }

    public static ItemType getUsingType() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Camera camera = mc.gameRenderer.getCamera();
        ClientPlayerEntity player = mc.player;

        if (player != null && camera.getFocusedEntity() == player && player.isUsingItem()) {
            ItemStack item = player.getActiveItem();

            switch (item.getUseAction()) {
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
        MinecraftClient mc = MinecraftClient.getInstance();
        HeldItemRenderer fp = mc.gameRenderer.firstPersonRenderer;
        HeldItemRendererAccessor accessor = (HeldItemRendererAccessor) fp;
        Camera camera = mc.gameRenderer.getCamera();
        ClientPlayerEntity player = mc.player;

        if (player != null && camera.getFocusedEntity() == player && !player.isRiding() && !player.isUsingItem() && !player.handSwinging) {
            float height = (accessor.getEquipProgressMainHand() - accessor.getPrevEquipProgressMainHand()) * partialTicks + accessor.getPrevEquipProgressMainHand();
<% if (mc == 162) { %>
            int currentSlot = player.inventory.selectedSlot;
            Object currentItem = player.inventory.getMainHandStack().getItem();
<% } else { %>
            int currentSlot = player.getInventory().selectedSlot;
            Object currentItem = player.getInventory().getMainHandStack().getItem();
<% } %>
            if (lastSwitchSlot == -1) {
                lastSwitchSlot = currentSlot;
                lastSwitchItem = currentItem;
            } else if (currentSlot != lastSwitchSlot || currentItem != lastSwitchItem) {
                lastSwitchSlot = currentSlot;
                lastSwitchItem = currentItem;
                itemSwitchCount++;
            }

<% if (mc == 162) { %>
            if (player.inventory.getMainHandStack().getItem() == accessor.getMainHand().getItem() && lastSlot == player.inventory.selectedSlot) {
<% } else { %>
            if (player.getInventory().getMainHandStack().getItem() == accessor.getMainHand().getItem() && lastSlot == player.getInventory().selectedSlot) {
<% } %>
                lastHandHeight = Math.max(lastHandHeight, height);

                return lastHandHeight;
            } else {
<% if (mc == 162) { %>
                lastSlot = player.inventory.selectedSlot;
<% } else { %>
                lastSlot = player.getInventory().selectedSlot;
<% } %>
                lastHandHeight = 0.0f;

                return height;
            }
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
