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
            ctx.drawTextWithShadow(tr, m.name, width - tr.getWidth(m.name) - 4, y, 0xFFFFFFFF);
            y += 10;
        }
    }
}
