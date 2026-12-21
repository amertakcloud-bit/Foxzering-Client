package com.foxzeringc.client.modules.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Shared, read-only combat statistics.
 *
 * <p>Attacks are observed through Fabric's {@code AttackEntityCallback} (the same event any
 * client uses; nothing is sent to the server). A hit counts as confirmed when the target's
 * hurt animation starts within half a second after the attack. Nothing here modifies gameplay.</p>
 */
public final class CombatTracker {
    private static final int CONFIRM_TICKS = 10;

    /** Last entity attacked (kept for a few seconds). */
    public static LivingEntity target;
    public static long lastAttackMs;
    public static long lastHitMs;
    public static int combo;
    public static int bestCombo;
    public static int attacks;
    public static int hits;
    public static double lastReach = -1;

    private static Entity pending;
    private static int pendingTick;
    private static double pendingReach;
    private static int tickCounter;
    private static boolean wasHurt;

    private CombatTracker() {}

    /** Records an attack on an entity by the local player. */
    public static void onAttack(Player player, Entity entity) {
        LocalPlayer self = Minecraft.getInstance().player;
        if (self == null || player != self) return;
        attacks++;
        pending = entity;
        pendingTick = tickCounter;
        pendingReach = reach(self, entity);
        lastAttackMs = System.currentTimeMillis();
        if (entity instanceof LivingEntity living) target = living;
    }

    /** Distance from the player's eyes to the closest point of the entity's hitbox. */
    private static double reach(Player player, Entity entity) {
        Vec3 eye = player.getEyePosition();
        AABB b = entity.getBoundingBox();
        double dx = Math.max(Math.max(b.minX - eye.x, 0), eye.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - eye.y, 0), eye.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - eye.z, 0), eye.z - b.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Advances the tracker; call once per client tick. */
    public static void tick(Minecraft mc) {
        LocalPlayer self = mc.player;
        if (self == null) return;
        tickCounter++;
        long now = System.currentTimeMillis();

        if (pending != null) {
            if (pending instanceof LivingEntity le && le.hurtTime >= 9) {
                combo++;
                bestCombo = Math.max(bestCombo, combo);
                hits++;
                lastHitMs = now;
                lastReach = pendingReach;
                pending = null;
            } else if (tickCounter - pendingTick > CONFIRM_TICKS) {
                pending = null;
            }
        }

        boolean hurt = self.hurtTime > 0;
        if (hurt && !wasHurt) combo = 0;
        wasHurt = hurt;
        if (combo > 0 && now - lastHitMs > 3000) combo = 0;
        if (target != null && now - lastAttackMs > 6000) target = null;
    }

    /** Clears all state (world change). */
    public static void reset() {
        target = null;
        pending = null;
        combo = 0;
        lastHitMs = 0;
        lastAttackMs = 0;
        lastReach = -1;
        wasHurt = false;
    }

    /** Clears counters including the session statistics. */
    public static void resetStats() {
        reset();
        bestCombo = 0;
        attacks = 0;
        hits = 0;
    }
}
