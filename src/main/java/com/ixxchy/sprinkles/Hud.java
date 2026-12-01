package com.ixxchy.sprinkles;

import com.ixxchy.sprinkles.modules.Module;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.List;

public final class Hud {
    private Hud() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        TextRenderer tr = Util.mc.textRenderer;
        ctx.drawTextWithShadow(tr, "Sprinkles", 4, 4, 0xFFFF69B4);

        List<Module> active = new ArrayList<>();
        for (Module m : ModuleManager.modules) if (m.isEnabled()) active.add(m);
        active.sort((x, y) -> tr.getWidth(y.name) - tr.getWidth(x.name));

        int width = ctx.getScaledWindowWidth();
        int y = 4;
        for (Module m : active) {
            int tw = tr.getWidth(m.name);
            int x = width - tw - 6;
            ctx.fill(x - 3, y - 1, width, y + 10, 0x90000000);
            ctx.fill(width - 2, y - 1, width, y + 10, 0xFFFF69B4);
            ctx.drawTextWithShadow(tr, m.name, x, y + 1, 0xFFFFFFFF);
            y += 11;
        }

        Module coords = ModuleManager.get("Coords");
        if (coords != null && coords.isEnabled() && Util.mc.player != null) {
            var pl = Util.mc.player;
            String dir = pl.getHorizontalFacing().asString();
            String text = (int) Math.floor(pl.getX()) + ", " + (int) Math.floor(pl.getY()) + ", "
                + (int) Math.floor(pl.getZ()) + "  " + dir;
            int h = ctx.getScaledWindowHeight();
            ctx.fill(2, h - 14, tr.getWidth(text) + 8, h - 2, 0x90000000);
            ctx.fill(2, h - 14, 4, h - 2, 0xFFFF69B4);
            ctx.drawTextWithShadow(tr, text, 7, h - 12, 0xFFFFFFFF);
        }

        Waypoints.render(ctx);
    }
}
