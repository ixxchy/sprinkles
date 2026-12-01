package com.ixxchy.sprinkles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;

import java.awt.Color;

/** Small 2D drawing helpers for ESP / HUD. */
public final class Draw {
    private Draw() {}

    public static int rgb(float hueDeg, int alpha) {
        int c = Color.HSBtoRGB((((hueDeg % 360) + 360) % 360) / 360f, 0.75f, 1f) & 0xFFFFFF;
        return (alpha << 24) | c;
    }

    public static int rainbow(double offset, double speed, int alpha) {
        float hue = (float) (((System.currentTimeMillis() * speed / 1000.0) + offset) % 360);
        return rgb(hue, alpha);
    }

    public static int withAlpha(int argb, int alpha) { return (alpha << 24) | (argb & 0xFFFFFF); }

    public static int lerpColor(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Anti-alias-free line via a rotated filled quad. */
    public static void line(DrawContext ctx, double x1, double y1, double x2, double y2, float thick, int color) {
        double dx = x2 - x1, dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 0.5f) return;
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate((float) x1, (float) y1);
        m.rotate((float) Math.atan2(dy, dx));
        ctx.fill(0, (int) Math.floor(-thick / 2f), (int) Math.ceil(len), (int) Math.ceil(thick / 2f) + (thick <= 1f ? 1 : 0), color);
        m.popMatrix();
    }

    public static void outline(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        ctx.fill(x1, y1, x2, y1 + 1, color);
        ctx.fill(x1, y2 - 1, x2, y2, color);
        ctx.fill(x1, y1, x1 + 1, y2, color);
        ctx.fill(x2 - 1, y1, x2, y2, color);
    }

    /** Only the four corners of a box. */
    public static void corners(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int l = Math.max(3, Math.min((x2 - x1), (y2 - y1)) / 4);
        ctx.fill(x1, y1, x1 + l, y1 + 1, color); ctx.fill(x1, y1, x1 + 1, y1 + l, color);
        ctx.fill(x2 - l, y1, x2, y1 + 1, color); ctx.fill(x2 - 1, y1, x2, y1 + l, color);
        ctx.fill(x1, y2 - 1, x1 + l, y2, color); ctx.fill(x1, y2 - l, x1 + 1, y2, color);
        ctx.fill(x2 - l, y2 - 1, x2, y2, color); ctx.fill(x2 - 1, y2 - l, x2, y2, color);
    }

    public static void label(DrawContext ctx, TextRenderer tr, String text, int cx, int y, int accent) {
        int tw = tr.getWidth(text);
        int x = cx - tw / 2;
        ctx.fill(x - 3, y - 2, x + tw + 3, y + 10, 0xB0000000);
        ctx.fill(x - 3, y + 9, x + tw + 3, y + 10, accent);
        ctx.drawTextWithShadow(tr, text, x, y, 0xFFFFFFFF);
    }

    public static void diamond(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int i = -r; i <= r; i++) {
            int span = r - Math.abs(i);
            ctx.fill(cx - span, cy + i, cx + span + 1, cy + i + 1, color);
        }
    }
}
