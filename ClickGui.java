package com.ixxchy.sprinkles;

import com.ixxchy.sprinkles.modules.Module;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Aurora menu. Left: module list (click = select, right-click or the pill = toggle).
 * Right: every setting of the selected module as a switch or slider (hue sliders show a colour strip).
 * Input is polled through GLFW so it doesn't depend on Screen method signatures that change between versions.
 * Open it with: Util.mc.setScreen(new ClickGui());
 */
public class ClickGui extends Screen {
    private Module selected;
    private boolean lDown, rDown, dragging;
    private String dragKey;
    private float open = 0f;           // fade-in animation
    private long last = System.nanoTime();

    public ClickGui() {
        super(Text.literal("Aurora"));
        if (!ModuleManager.modules.isEmpty()) selected = ModuleManager.modules.get(0);
    }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.nanoTime();
        open = Math.min(1f, open + (now - last) / 1e9f * 6f);
        last = now;
        float a = 1f - (1f - open) * (1f - open);

        long win = client.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean lClick = l && !lDown, rClick = r && !rDown;
        lDown = l; rDown = r;
        if (!l) { dragging = false; dragKey = null; }

        ctx.fillGradient(0, 0, width, height, Draw.withAlpha(0x0A0A1E, (int) (190 * a)), Draw.withAlpha(0x240F3C, (int) (200 * a)));

        int pw = Math.min(width - 20, 420), ph = Math.min(height - 20, 290);
        int px = (width - pw) / 2, py = (height - ph) / 2 + (int) ((1f - a) * 12);
        int split = px + 112;
        ctx.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, Draw.withAlpha(Draw.rainbow(0, 40, 255), (int) (255 * a)));
        ctx.fill(px, py, px + pw, py + ph, Draw.withAlpha(0x0E0E18, (int) (245 * a)));
        ctx.fill(px, py, split, py + ph, Draw.withAlpha(0x14141F, (int) (255 * a)));
        ctx.fill(px, py, px + pw, py + 20, Draw.withAlpha(0x181826, (int) (255 * a)));

        // title
        String title = "Aurora";
        int tx = px + 8;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            ctx.drawTextWithShadow(textRenderer, ch, tx, py + 6, Draw.rainbow(i * 25, 60, 255));
            tx += textRenderer.getWidth(ch);
        }
        ctx.drawTextWithShadow(textRenderer, "ESC to close", px + pw - 70, py + 6, 0xFF6A7088);

        // module list
        int y = py + 24;
        for (Module m : new ArrayList<>(ModuleManager.modules)) {
            boolean hover = mx >= px && mx < split && my >= y && my < y + 13;
            boolean sel = m == selected;
            if (sel) ctx.fill(px + 2, y, split - 2, y + 13, 0x30FFFFFF);
            else if (hover) ctx.fill(px + 2, y, split - 2, y + 13, 0x18FFFFFF);
            if (m.isEnabled()) ctx.fill(px + 2, y, px + 4, y + 13, Draw.rainbow(y * 2, 60, 255));
            ctx.drawTextWithShadow(textRenderer, m.name, px + 8, y + 3, m.isEnabled() ? 0xFFFFFFFF : 0xFF8890A0);
            pill(ctx, split - 22, y + 3, m.isEnabled());
            if (hover) {
                if (rClick || (lClick && mx >= split - 24)) m.toggle();
                else if (lClick) selected = m;
            }
            y += 14;
        }

        // settings
        if (selected == null) return;
        ctx.drawTextWithShadow(textRenderer, selected.name, split + 8, py + 26, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, selected.description, split + 8, py + 38, 0xFF6A7088);
        int colW = (pw - 112 - 16) / 2;
        int rowH = 20;
        int rowsPerCol = Math.max(1, (ph - 56) / rowH);
        int idx = 0;
        List<String> keys = new ArrayList<>(selected.settings.keySet());
        for (String key : keys) {
            int cx = split + 8 + (idx / rowsPerCol) * (colW + 4);
            int cy = py + 52 + (idx % rowsPerCol) * rowH;
            idx++;
            boolean inside = mx >= cx && mx < cx + colW && my >= cy && my < cy + rowH - 2;
            double v = selected.settings.get(key);
            if (selected.toggles.contains(key)) {
                ctx.drawTextWithShadow(textRenderer, key, cx, cy + 3, 0xFFC8CCDA);
                pill(ctx, cx + colW - 22, cy + 3, v > 0.5);
                if (inside && lClick) selected.settings.put(key, v > 0.5 ? 0.0 : 1.0);
            } else {
                double[] rg = selected.ranges.getOrDefault(key, new double[]{0, 100});
                boolean hue = key.endsWith("Hue");
                String val = hue ? String.valueOf((int) v) : (rg[1] - rg[0] >= 50 ? String.valueOf((int) v) : String.format("%.2f", v));
                ctx.drawTextWithShadow(textRenderer, key, cx, cy, 0xFFC8CCDA);
                ctx.drawTextWithShadow(textRenderer, val, cx + colW - 8 - textRenderer.getWidth(val), cy, 0xFFFFFFFF);
                int bx = cx, bw = colW - 6, by = cy + 11;
                if (hue) {
                    for (int i = 0; i < bw; i += 2) ctx.fill(bx + i, by, bx + i + 2, by + 4, Draw.rgb(360f * i / bw, 255));
                    ctx.fill(bx + bw + 1, by - 1, bx + bw + 5, by + 5, Draw.rgb((float) v, 255));
                } else ctx.fill(bx, by, bx + bw, by + 4, 0xFF262636);
                float t = (float) ((v - rg[0]) / (rg[1] - rg[0]));
                t = Math.max(0f, Math.min(1f, t));
                if (!hue) ctx.fill(bx, by, bx + (int) (bw * t), by + 4, Draw.rainbow(cy * 2, 60, 255));
                int kx = bx + (int) (bw * t);
                ctx.fill(kx - 1, by - 2, kx + 2, by + 6, 0xFFFFFFFF);
                if (inside && lClick && my >= cy + 8) { dragging = true; dragKey = key; }
                if (dragging && key.equals(dragKey)) {
                    double nt = Math.max(0, Math.min(1, (mx - bx) / (double) bw));
                    double nv = rg[0] + nt * (rg[1] - rg[0]);
                    nv = (rg[1] - rg[0] >= 50) ? Math.round(nv) : Math.round(nv * 20) / 20.0;
                    selected.settings.put(key, nv);
                }
            }
        }
    }

    private void pill(DrawContext ctx, int x, int y, boolean on) {
        ctx.fill(x, y, x + 18, y + 8, on ? Draw.rainbow(x, 60, 255) : 0xFF30303F);
        ctx.fill(on ? x + 11 : x + 1, y + 1, on ? x + 17 : x + 7, y + 7, 0xFFFFFFFF);
    }
}
