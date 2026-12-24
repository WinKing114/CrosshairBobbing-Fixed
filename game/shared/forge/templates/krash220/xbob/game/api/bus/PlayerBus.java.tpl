package krash220.xbob.game.api.bus;

import java.util.ArrayList;
import java.util.List;

import krash220.xbob.mixin.LivingEntityAccessor;
import net.minecraft.client.Minecraft;
<% if (mc == 162) { %>
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DamageSource;
<% } else { %>
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
<% } %>
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PlayerBus {

    private static boolean registered;
    private static final List<AttackHandler> attack = new ArrayList<>();
    private static Entity attackTarget;
    private static CriticalHitEvent criticalHit;

    @FunctionalInterface
    public interface AttackHandler {
        void onAttack(float damage, boolean directHit, boolean critical);
    }

    public static void registerAttack(AttackHandler attack) {
        if (!registered) {
            MinecraftForge.EVENT_BUS.register(PlayerBus.class);
            registered = true;
        }

        PlayerBus.attack.add(attack);
    }

    public static void beginAttack(Entity target) {
        attackTarget = target;
        criticalHit = null;
    }

    public static void endAttack() {
        beginAttack(null);
    }

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
<% if (mc <= 170) { %>
        if (event.getPlayer() == Minecraft.getInstance().player && event.getTarget() == attackTarget) {
<% } else { %>
        if (event.getEntity() == Minecraft.getInstance().player && event.getTarget() == attackTarget) {
<% } %>
            // Read the result after all Forge listeners have run, at the damage callback.
            criticalHit = event;
        }
    }

    private static boolean isCriticalHit(LivingEntity entity, float damage) {
        if (entity != attackTarget || criticalHit == null) {
            return damage > 1.0f; // Preserve legacy feedback outside the client attack path.
        }
        Event.Result result = criticalHit.getResult();
        return result == Event.Result.ALLOW || (result == Event.Result.DEFAULT && criticalHit.isVanillaCritical());
    }

    @SuppressWarnings("resource")
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
<% if (mc <= 170) { %>
        LivingEntity entity = event.getEntityLiving();
<% } else { %>
        LivingEntity entity = event.getEntity();
<% } %>
        DamageSource source = event.getSource();

<% if (mc <= 193) { %>
        if (entity.level.isClientSide) {
<% } else { %>
        if (entity.level().isClientSide) {
<% } %>
            if (!entity.isInvulnerableTo(source) && !entity.isDeadOrDying()) {
                if (source.getEntity() == Minecraft.getInstance().player) {
                    boolean directHit = source.getDirectEntity() == source.getEntity();
                    float damage = (directHit ? event.getAmount() : 1.0f) * (((LivingEntityAccessor) entity).isDamageSourceBlocked(source) ? 0 : 1);

                    boolean critical = directHit && damage > 0.01f && isCriticalHit(entity, damage);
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
