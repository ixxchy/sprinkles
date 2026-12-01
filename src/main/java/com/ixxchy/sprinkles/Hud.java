package com.ixxchy.sprinkles;

import com.ixxchy.sprinkles.modules.Module;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Hud {
    private static final Map<String, Float> anim = new HashMap<>();
    private static long last = System.nanoTime();

    private Hud() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        var mc = Util.mc;
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        float td = tick.getTickProgress(false);
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;

        // world-space overlays (ESP, tracers, radar) first so the HUD sits on top
        Projection.begin(td, w, h);
        for (Module m : ModuleManager.modules) {
            if (!m.isEnabled()) continue;
            try { m.onRender(ctx, td); }
            catch (Exception e) { m.setEnabled(false); Util.msg(m.name + " render error, disabled: " + e); }
        }

        watermark(ctx, tr);
        arrayList(ctx, tr, w, dt);
        infoBar(ctx, tr, h);
        Waypoints.render(ctx);
    }

    private static void watermark(DrawContext ctx, TextRenderer tr) {
        String name = "Sprinkles";
        int x = 6;
        ctx.fill(3, 3, 6 + tr.getWidth(name) + 28, 15, 0x90101018);
        ctx.fill(3, 3, 5, 15, Draw.rainbow(0, 60, 255));
        for (int i = 0; i < name.length(); i++) {
            String ch = String.valueOf(name.charAt(i));
            ctx.drawTextWithShadow(tr, ch, x + 3, 5, Draw.rainbow(i * 25, 60, 255));
            x += tr.getWidth(ch);
        }
        ctx.drawTextWithShadow(tr, " 0.4", x + 3, 5, 0xFF8890A0);
    }

    private static void arrayList(DrawContext ctx, TextRenderer tr, int w, float dt) {
        List<Module> rows = new ArrayList<>();
        for (Module m : ModuleManager.modules) {
            float cur = anim.getOrDefault(m.name, 0f);
            float target = m.isEnabled() ? 1f : 0f;
            cur += (target - cur) * Math.min(1f, dt * 14f);      // smooth slide in / out
            if (Math.abs(target - cur) < 0.01f) cur = target;
            anim.put(m.name, cur);
            if (cur > 0f) rows.add(m);
        }
        rows.sort((a, b) -> tr.getWidth(b.name) - tr.getWidth(a.name));

        float y = 4;
        int idx = 0;
        for (Module m : rows) {
            float p = anim.get(m.name);
            int tw = tr.getWidth(m.name);
            int x = (int) (w - (tw + 9) * easeOut(p));
            int yi = (int) y;
            int accent = Draw.rainbow(idx * 18, 60, (int) (255 * p));
            ctx.fill(x - 2, yi - 1, w, yi + 11, Draw.withAlpha(0x101018, (int) (170 * p)));
            ctx.fill(x - 3, yi - 1, x - 2, yi + 11, accent);
            ctx.drawTextWithShadow(tr, m.name, x + 1, yi + 1, Draw.withAlpha(accent, Math.max(5, (int) (255 * p))));
            y += 12 * p;                                            // rows push each other smoothly
            idx++;
        }
    }

    private static void infoBar(DrawContext ctx, TextRenderer tr, int h) {
        var mc = Util.mc;
        ClientPlayerEntity pl = mc.player;
        StringBuilder sb = new StringBuilder();
        Module coords = ModuleManager.get("Coords");
        if (coords != null && coords.isEnabled())
            sb.append((int) Math.floor(pl.getX())).append(", ").append((int) Math.floor(pl.getY())).append(", ")
              .append((int) Math.floor(pl.getZ())).append(" ").append(pl.getHorizontalFacing().asString()).append("   ");
        sb.append(mc.getCurrentFps()).append(" fps");
        PlayerListEntry me = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(pl.getUuid());
        if (me != null) sb.append("   ").append(me.getLatency()).append(" ms");
        double speed = Math.hypot(pl.getVelocity().x, pl.getVelocity().z) * 20;
        sb.append("   ").append(String.format("%.1f", speed)).append(" b/s");
        int totems = 0;
        for (int i = 0; i < pl.getInventory().size(); i++)
            if (pl.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) totems += pl.getInventory().getStack(i).getCount();
        if (totems > 0 || (coords != null && coords.isEnabled())) sb.append("   totems ").append(totems);

        String text = sb.toString();
        ctx.fill(2, h - 15, tr.getWidth(text) + 10, h - 2, 0x90101018);
        ctx.fill(2, h - 15, 4, h - 2, Draw.rainbow(180, 60, 255));
        ctx.drawTextWithShadow(tr, text, 7, h - 12, 0xFFFFFFFF);
    }

    private static float easeOut(float t) { return 1f - (1f - t) * (1f - t) * (1f - t); }
}
