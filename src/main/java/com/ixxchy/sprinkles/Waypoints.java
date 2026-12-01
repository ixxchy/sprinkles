package com.ixxchy.sprinkles;

import com.ixxchy.sprinkles.modules.BaseFinder;
import com.ixxchy.sprinkles.modules.Module;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

/**
 * Draws BaseFinder waypoints on the HUD. Projects each world position to the screen
 * using the player's view direction, so it needs no render-matrix access.
 * Waypoints that are off-screen get pinned to the screen edge as a marker.
 */
public final class Waypoints {
    private static final String LABEL = "Sus Area";
    private static final int ACCENT = 0xFFFF4D6D;

    private Waypoints() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = Util.mc;
        Module bf = ModuleManager.get("BaseFinder");
        if (bf == null || !bf.isEnabled() || mc.player == null) return;
        if (bf.settings.getOrDefault("waypoints", 1.0) < 0.5) return;
        if (BaseFinder.waypoints.isEmpty()) return;

        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        Vec3d eye = Util.eye(mc.player);

        double yaw = Math.toRadians(mc.player.getYaw());
        double pitch = Math.toRadians(mc.player.getPitch());
        Vec3d fwd = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d up = right.crossProduct(fwd);

        double tanV = Math.tan(Math.toRadians((double) mc.options.getFov().getValue()) / 2.0);
        double tanH = tanV * w / (double) h;
        int margin = 14;

        for (Vec3d target : BaseFinder.waypoints.values()) {
            Vec3d d = target.subtract(eye);
            double dist = d.length();
            double x = d.dotProduct(right), y = d.dotProduct(up), z = d.dotProduct(fwd);

            double dx, dy;
            boolean ahead = z > 0.1;
            if (ahead) {
                dx = (x / z) / tanH * (w / 2.0);
                dy = -(y / z) / tanV * (h / 2.0);
            } else {
                dx = x;
                dy = -y;
                if (Math.abs(dx) < 1e-6 && Math.abs(dy) < 1e-6) dy = 1;
            }

            double maxX = w / 2.0 - margin, maxY = h / 2.0 - margin;
            boolean clamped = !ahead || Math.abs(dx) > maxX || Math.abs(dy) > maxY;
            if (clamped) {
                double t = Math.min(maxX / Math.max(Math.abs(dx), 1e-6), maxY / Math.max(Math.abs(dy), 1e-6));
                dx *= t;
                dy *= t;
            }
            int sx = (int) Math.round(w / 2.0 + dx);
            int sy = (int) Math.round(h / 2.0 + dy);

            // marker
            ctx.fill(sx - 4, sy - 4, sx + 4, sy + 4, 0xFF000000);
            ctx.fill(sx - 3, sy - 3, sx + 3, sy + 3, ACCENT);

            if (!clamped) {
                String text = LABEL + "  " + (int) dist + "m";
                int tw = tr.getWidth(text);
                int lx = sx - tw / 2;
                ctx.fill(lx - 3, sy - 19, lx + tw + 3, sy - 7, 0xB0000000);
                ctx.fill(lx - 3, sy - 8, lx + tw + 3, sy - 7, ACCENT);
                ctx.drawTextWithShadow(tr, text, lx, sy - 17, 0xFFFFFFFF);
            }
        }
    }
}
