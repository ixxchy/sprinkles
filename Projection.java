package com.ixxchy.sprinkles;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** World -> screen math (same approach Waypoints already uses). Call begin() once per frame. */
public final class Projection {
    private static Vec3d eye, fwd, right, up;
    private static double tanV, tanH;
    private static int w, h;

    private Projection() {}

    public static void begin(float tickDelta, int width, int height) {
        ClientPlayerEntity p = Util.mc.player;
        w = width; h = height;
        eye = p.getLerpedPos(tickDelta).add(0, p.getStandingEyeHeight(), 0);
        double yaw = Math.toRadians(p.getYaw(tickDelta));
        double pitch = Math.toRadians(p.getPitch(tickDelta));
        fwd = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        up = right.crossProduct(fwd);
        tanV = Math.tan(Math.toRadians(Util.mc.options.getFov().getValue()) / 2.0);
        tanH = tanV * width / (double) height;
    }

    public static Vec3d eye() { return eye; }
    public static int width() { return w; }
    public static int height() { return h; }

    /** Returns {x, y} in GUI pixels, or null if the point is behind the camera. */
    public static double[] project(Vec3d t) {
        Vec3d d = t.subtract(eye);
        double z = d.dotProduct(fwd);
        if (z <= 0.05) return null;
        double x = d.dotProduct(right), y = d.dotProduct(up);
        return new double[]{ w / 2.0 + x / z / tanH * (w / 2.0), h / 2.0 - y / z / tanV * (h / 2.0) };
    }

    /**
     * Screen position for a tracer end. Always returns a point: if the target is
     * off-screen or behind you, it's clamped to the screen edge in its direction.
     * result[2] = 1 when clamped.
     */
    public static double[] projectClamped(Vec3d t, int margin) {
        Vec3d d = t.subtract(eye);
        double x = d.dotProduct(right), y = d.dotProduct(up), z = d.dotProduct(fwd);
        double dx, dy;
        if (z > 0.1) { dx = x / z / tanH * (w / 2.0); dy = -(y / z) / tanV * (h / 2.0); }
        else { dx = x; dy = -y; if (Math.abs(dx) < 1e-6 && Math.abs(dy) < 1e-6) dy = 1; }
        double maxX = w / 2.0 - margin, maxY = h / 2.0 - margin;
        boolean clamped = z <= 0.1 || Math.abs(dx) > maxX || Math.abs(dy) > maxY;
        if (clamped) {
            double s = Math.min(maxX / Math.max(Math.abs(dx), 1e-6), maxY / Math.max(Math.abs(dy), 1e-6));
            dx *= s; dy *= s;
        }
        return new double[]{ w / 2.0 + dx, h / 2.0 + dy, clamped ? 1 : 0 };
    }
}
