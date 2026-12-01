package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Draw;
import com.ixxchy.sprinkles.Projection;
import com.ixxchy.sprinkles.Util;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

import java.util.Map;

/**
 * Lines from you to players and to flagged bases. Off-screen targets clamp to the
 * screen edge so the line always points the right way.
 * Tune with: .set tracers <setting> <value>
 */
public class Tracers extends Module {
    public Tracers() {
        super("Tracers", "Lines to players and found bases.");
        settings.put("players", 1.0);
        settings.put("bases", 1.0);
        settings.put("origin", 0.0);        // 0 = crosshair, 1 = bottom of screen
        settings.put("thickness", 1.5);
        settings.put("range", 256.0);       // players only; bases ignore range
        settings.put("fade", 1.0);          // far = more transparent
        settings.put("baseLabels", 1.0);    // "Base 14 blocks - 312m" at the end of the line
        settings.put("chests", 0.0);        // tracers to chests (needs ESP storage on)
        settings.put("chestHue", 200.0);
        settings.put("markerSize", 4.0);    // end-of-line diamond size
        range("thickness", 0.5, 6); range("range", 16, 1024); range("markerSize", 0, 10);
        settings.put("rainbow", 0.0);
        settings.put("playerHue", 345.0);
        settings.put("friendHue", 130.0);
        settings.put("baseHue", 45.0);      // used when heat = 0
        settings.put("heat", 1.0);          // colour bases by storage count (bigger = hotter)
    }

    @Override
    public void onRender(DrawContext ctx, float tickDelta) {
        int w = Projection.width(), h = Projection.height();
        double ox = w / 2.0, oy = num("origin") < 0.5 ? h / 2.0 : h - 2;
        float th = (float) num("thickness");
        int i = 0;

        if (on("players"))
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player || !p.isAlive() || p.isSpectator()) continue;
                double dist = mc.player.distanceTo(p);
                if (dist > num("range")) continue;
                boolean friend = Util.friends.contains(p.getName().getString().toLowerCase());
                int col = on("rainbow") ? Draw.rainbow(i++ * 20, 60, 255)
                        : Draw.rgb((float) num(friend ? "friendHue" : "playerHue"), 255);
                Vec3d t = p.getLerpedPos(tickDelta).add(0, p.getHeight() / 2, 0);
                tracer(ctx, ox, oy, t, th, col, dist, num("range"), null);
            }

        if (on("chests"))
            for (net.minecraft.util.math.Box b : ESP.storage) {
                Vec3d c = b.getCenter();
                int col = on("rainbow") ? Draw.rainbow(i++ * 20, 60, 255) : Draw.rgb((float) num("chestHue"), 255);
                double dist = c.distanceTo(Projection.eye());
                tracer(ctx, ox, oy, c, th, col, dist, num("range"), null);
            }

        if (on("bases")) {
            for (Map.Entry<ChunkPos, Vec3d> e : BaseFinder.waypoints.entrySet()) {
                int count = BaseFinder.flagged.getOrDefault(e.getKey(), 0);
                int col;
                if (on("rainbow")) col = Draw.rainbow(i++ * 20, 60, 255);
                else if (on("heat")) {
                    // 6 blocks ~ yellow, 30+ blocks ~ red
                    float t = Math.min(1f, Math.max(0f, (count - 6f) / 24f));
                    col = Draw.rgb(60f * (1f - t), 255);
                } else col = Draw.rgb((float) num("baseHue"), 255);
                Vec3d t = e.getValue();
                double dist = t.distanceTo(Projection.eye());
                tracer(ctx, ox, oy, t, th + 0.5f, col, dist, 0,
                        on("baseLabels") ? "Base (" + count + ") " + (int) dist + "m" : null);
            }
        }
    }

    private void tracer(DrawContext ctx, double ox, double oy, Vec3d target, float th, int col,
                        double dist, double fadeRange, String label) {
        double[] p = Projection.projectClamped(target, 14);
        int a = 255;
        if (on("fade") && fadeRange > 0) a = (int) (255 * Math.max(0.25, 1.0 - dist / fadeRange));
        int c = Draw.withAlpha(col, a);
        Draw.line(ctx, ox, oy, p[0], p[1], th + 2f, Draw.withAlpha(0xFF000000, a / 3));  // soft shadow
        Draw.line(ctx, ox, oy, p[0], p[1], th, c);
        int px = (int) Math.round(p[0]), py = (int) Math.round(p[1]);
        if (p[2] > 0.5) Draw.diamond(ctx, px, py, 5, c);          // off-screen: arrow marker
        else { int ms = (int) num("markerSize"); Draw.diamond(ctx, px, py, ms, 0xFF000000); Draw.diamond(ctx, px, py, Math.max(0, ms - 1), c); }
        if (label != null && p[2] < 0.5) Draw.label(ctx, mc.textRenderer, label, px, py - 18, c);
    }
}
