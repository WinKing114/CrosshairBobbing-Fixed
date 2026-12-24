package krash220.xbob.game.api.bus;

import java.util.ArrayList;
import java.util.List;

import krash220.xbob.mixin.LivingEntityAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;

public class PlayerBus {

    private static final List<AttackHandler> attack = new ArrayList<>();
    private static Entity attackTarget;
    private static boolean criticalAttack;

    @FunctionalInterface
    public interface AttackHandler {
        void onAttack(float damage, boolean directHit, boolean critical);
    }

    public static void registerAttack(AttackHandler attack) {
        PlayerBus.attack.add(attack);
    }

    public static void beginAttack(PlayerEntity player, Entity target) {
        attackTarget = player == MinecraftClient.getInstance().player ? target : null;
        // Snapshot the vanilla criteria before PlayerEntity.attack resets the cooldown.
        criticalAttack = attackTarget instanceof LivingEntity && player.getAttackCooldownProgress(0.5f) > 0.9f
            && player.fallDistance > 0.0f && !player.isOnGround() && !player.isClimbing()
            && !player.isTouchingWater() && !player.hasStatusEffect(StatusEffects.BLINDNESS)
            && !player.hasVehicle() && !player.isSprinting();
    }

    public static void endAttack() {
        attackTarget = null;
    }

    @SuppressWarnings("resource")
    public static void onAttack(LivingEntity entity, DamageSource source, float damage) {
<% if (mc <= 193) { %>
        if (entity.world.isClient) {
<% } else { %>
        if (entity.getWorld().isClient) {
<% } %>
            if (!entity.isInvulnerableTo(source) && !entity.isDead()) {
                if (source.getAttacker() == MinecraftClient.getInstance().player) {
                    boolean directHit = source.getSource() == source.getAttacker();
                    damage = (directHit ? damage : 1.0f) * (((LivingEntityAccessor) entity).blockedByShield(source) ? 0 : 1);

                    boolean critical = directHit && damage > 0.01f && (entity == attackTarget ? criticalAttack : damage > 1.0f);
                    for (AttackHandler handler : attack) {
                        handler.onAttack(damage, directHit, critical);
                    }
                }
            }
        }
    }

    public static void onBreakBlock() {
        for (AttackHandler handler : attack) {
            handler.onAttack(0.6f, false, false);
        }
    }
}
