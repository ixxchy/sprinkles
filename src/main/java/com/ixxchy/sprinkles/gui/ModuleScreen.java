package com.ixxchy.sprinkles.gui;

import com.ixxchy.sprinkles.modules.Module;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Module menu: one button per module. Click to toggle. Opened/closed with Right Ctrl. */
public class ModuleScreen extends Screen {
    public ModuleScreen() {
        super(Text.literal("Sprinkles"));
    }

    @Override
    protected void init() {
        int w = 140, h = 20, gap = 4;
        int cols = Math.min(3, ModuleManager.modules.size());
        int startX = (width - (cols * w + (cols - 1) * gap)) / 2;
        int startY = 40;

        int i = 0;
        for (Module m : ModuleManager.modules) {
            int x = startX + (i % cols) * (w + gap);
            int y = startY + (i / cols) * (h + gap);
            ButtonWidget button = ButtonWidget.builder(label(m), btn -> {
                m.toggle();
                btn.setMessage(label(m));
            }).dimensions(x, y, w, h).build();
            addDrawableChild(button);
            i++;
        }
    }

    private static Text label(Module m) {
        return Text.literal(m.name + ": " + (m.isEnabled() ? "ON" : "OFF"))
            .formatted(m.isEnabled() ? Formatting.GREEN : Formatting.GRAY);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Sprinkles  (Right Ctrl to close)", width / 2, 15, 0xFFFF69B4);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
