package com.ixxchy.sprinkles;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public final class Util {
    public static final MinecraftClient mc = MinecraftClient.getInstance();
    public static final Set<String> friends = new HashSet<>();

    private Util() {}

    public static void msg(String s) {
        if (mc.player != null) mc.player.sendMessage(Text.literal("\u00a7d[Aurora] \u00a7f" + s), false);
    }

    public static Vec3d pos(Entity e) {
        return new Vec3d(e.getX(), e.getY(), e.getZ());
    }

    public static Vec3d eye(Entity e) {
        return new Vec3d(e.getX(), e.getEyeY(), e.getZ());
    }

    public static PlayerEntity nearestTarget(double range) {
        PlayerEntity best = null;
        double bestDist = range;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive() || p.isSpectator()) continue;
            if (friends.contains(p.getName().getString().toLowerCase())) continue;
            double d = mc.player.distanceTo(p);
            if (d <= bestDist) { bestDist = d; best = p; }
        }
        return best;
    }

    public static int findHotbar(Predicate<ItemStack> test) {
        for (int i = 0; i < 9; i++) {
            if (test.test(mc.player.getInventory().getStack(i))) return i;
        }
        return -1;
    }

    public static void select(int slot) {
        if (slot >= 0) mc.player.getInventory().setSelectedSlot(slot);
    }

    /** Matches items by registry name ending, e.g. "_spear", "_axe", "_sword". */
    public static boolean nameEnds(ItemStack s, String suffix) {
        return Registries.ITEM.getId(s.getItem()).getPath().endsWith(suffix);
    }

    public static void lookAt(Vec3d target) {
        Vec3d eye = eye(mc.player);
        double dx = target.x - eye.x, dy = target.y - eye.y, dz = target.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        mc.player.setYaw((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        mc.player.setPitch((float) -Math.toDegrees(Math.atan2(dy, flat)));
    }

    public static boolean cooldownReady() {
        return mc.player.getAttackCooldownProgress(0.5f) >= 0.95f;
    }

    public static void attack(Entity e) {
        mc.interactionManager.attackEntity(mc.player, e);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    /** Absolute yaw difference (degrees) between where you look and the target point. */
    public static double yawDelta(Vec3d target) {
        Vec3d eye = eye(mc.player);
        double yaw = Math.toDegrees(Math.atan2(target.z - eye.z, target.x - eye.x)) - 90.0;
        return Math.abs(MathHelper.wrapDegrees(yaw - mc.player.getYaw()));
    }

    /** Turns toward the target by at most maxStep degrees per call (smooth aim). jitter adds random wobble. */
    public static void smoothLookAt(Vec3d target, double maxStep, double jitter) {
        Vec3d eye = eye(mc.player);
        double dx = target.x - eye.x, dy = target.y - eye.y, dz = target.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        double ty = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        double tp = -Math.toDegrees(Math.atan2(dy, flat));
        double dyaw = MathHelper.wrapDegrees(ty - mc.player.getYaw());
        double dpitch = tp - mc.player.getPitch();
        dyaw = MathHelper.clamp(dyaw, -maxStep, maxStep);
        dpitch = MathHelper.clamp(dpitch, -maxStep, maxStep);
        if (jitter > 0) {
            java.util.concurrent.ThreadLocalRandom r = java.util.concurrent.ThreadLocalRandom.current();
            dyaw += (r.nextDouble() - 0.5) * jitter;
            dpitch += (r.nextDouble() - 0.5) * jitter;
        }
        mc.player.setYaw((float) (mc.player.getYaw() + dyaw));
        mc.player.setPitch((float) MathHelper.clamp(mc.player.getPitch() + dpitch, -90, 90));
    }
}
