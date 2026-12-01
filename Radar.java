package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Draw;
import com.ixxchy.sprinkles.Projection;
import com.ixxchy.sprinkles.Util;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Rotating top-down radar with players and found bases. */
public class Radar extends Module {
    public Radar() {
        super("Radar", "Mini radar for players and bases.");
        settings.put("size", 90.0);      // box size in px
        settings.put("range", 96.0);     // blocks shown edge to edge radius
        settings.put("x", 6.0);
        settings.put("y", 20.0);
        range("size", 40, 200); range("range", 16, 256); range("x", 0, 600); range("y", 0, 400);
        settings.put("bases", 1.0);
        settings.put("rainbow", 1.0);    // animated border
    }

    @Override
    public void onRender(DrawContext ctx, float tickDelta) {
        int s = (int) num("size"), x = (int) num("x"), y = (int) num("y");
        int cx = x + s / 2, cy = y + s / 2;
        double scale = (s / 2.0 - 4) / num("range");
        int accent = on("rainbow") ? Draw.rainbow(0, 60, 255) : 0xFFFF6B8B;

        ctx.fill(x, y, x + s, y + s, 0xB0101018);
        ctx.fill(x, y, x + s, y + 2, accent);
        Draw.outline(ctx, x, y, x + s, y + s, Draw.withAlpha(accent, 140));
        ctx.fill(cx, y + 3, cx + 1, y + s - 1, 0x30FFFFFF);
        ctx.fill(x + 1, cy, x + s - 1, cy + 1, 0x30FFFFFF);

        Vec3d me = Projection.eye();
        double yaw = Math.toRadians(mc.player.getYaw(tickDelta));
        Vec3d fwd = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));

        if (on("bases"))
            for (var e : BaseFinder.waypoints.values()) {
                int[] p = place(e.subtract(me), fwd, right, scale, s);
                Draw.diamond(ctx, cx + p[0], cy + p[1], 3, 0xFFFFC040);
            }

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive() || p.isSpectator()) continue;
            int[] o = place(p.getLerpedPos(tickDelta).subtract(me), fwd, right, scale, s);
            boolean friend = Util.friends.contains(p.getName().getString().toLowerCase());
            int col = friend ? 0xFF50FF80 : 0xFFFF4060;
            ctx.fill(cx + o[0] - 2, cy + o[1] - 2, cx + o[0] + 2, cy + o[1] + 2, 0xFF000000);
            ctx.fill(cx + o[0] - 1, cy + o[1] - 1, cx + o[0] + 1, cy + o[1] + 1, col);
        }
        ctx.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF000000);
        ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, "N", x + s - 9, y + 5, 0xFF8890A0);
    }

    /** Offset in radar pixels, clamped to the box so far targets sit on the edge. */
    private int[] place(Vec3d d, Vec3d fwd, Vec3d right, double scale, int size) {
        double px = d.dotProduct(right) * scale, py = -d.dotProduct(fwd) * scale;
        double lim = size / 2.0 - 4, m = Math.max(Math.abs(px), Math.abs(py));
        if (m > lim) { px *= lim / m; py *= lim / m; }
        return new int[]{ (int) Math.round(px), (int) Math.round(py) };
    }
}
