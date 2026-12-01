package com.ixxchy.sprinkles.gui;

import com.ixxchy.sprinkles.modules.Module;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Custom-styled module menu: one card per module. Click a card to toggle. Right Ctrl opens/closes. */
public class ModuleScreen extends Screen {
    private static final int ACCENT = 0xFFFF69B4;
    private static final int CARD_W = 210, CARD_H = 36, GAP = 6, COLS = 3;

    public ModuleScreen() {
        super(Text.literal("Sprinkles"));
    }

    private int panelW() { return COLS * CARD_W + (COLS - 1) * GAP + 24; }

    private int panelH() {
        int rows = (ModuleManager.modules.size() + COLS - 1) / COLS;
        return 44 + rows * (CARD_H + GAP) + 22;
    }

    private int panelX() { return (width - panelW()) / 2; }
    private int panelY() { return Math.max(8, (height - panelH()) / 2); }

    @Override
    protected void init() {
        int startX = panelX() + 12;
        int startY = panelY() + 44;
        int i = 0;
        for (Module m : ModuleManager.modules) {
            int x = startX + (i % COLS) * (CARD_W + GAP);
            int y = startY + (i / COLS) * (CARD_H + GAP);
            addDrawableChild(new Card(x, y, m));
            i++;
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xD0090912, 0xE02A0F2E);

        int px = panelX(), py = panelY(), pw = panelW(), ph = panelH();
        ctx.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, 0xFF3A1B3F);
        ctx.fill(px, py, px + pw, py + ph, 0xF0121018);
        ctx.fill(px, py, px + pw, py + 3, ACCENT);
        ctx.fillGradient(px, py + 3, px + pw, py + 40, 0x40FF69B4, 0x00FF69B4);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int px = panelX(), py = panelY(), pw = panelW(), ph = panelH();

        ctx.drawTextWithShadow(textRenderer, "SPRINKLES", px + 12, py + 14, ACCENT);
        String ver = "v0.3.1";
        ctx.drawTextWithShadow(textRenderer, ver, px + 12 + textRenderer.getWidth("SPRINKLES ") , py + 14, 0xFF7A6A80);

        int active = 0;
        for (Module m : ModuleManager.modules) if (m.isEnabled()) active++;
        String count = active + " / " + ModuleManager.modules.size() + " active";
        ctx.drawTextWithShadow(textRenderer, count, px + pw - 12 - textRenderer.getWidth(count), py + 14, 0xFFB9A9C0);

        String hint = "Right Ctrl to close";
        ctx.drawTextWithShadow(textRenderer, hint, px + (pw - textRenderer.getWidth(hint)) / 2, py + ph - 14, 0xFF6F6376);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** A module card. Extends ButtonWidget so clicks work as normal; drawIcon runs after the vanilla
     *  button texture and paints an opaque card over it. */
    private final class Card extends ButtonWidget {
        private final Module module;

        Card(int x, int y, Module module) {
            super(x, y, CARD_W, CARD_H, net.minecraft.text.Text.literal(module.name), btn -> module.toggle(), DEFAULT_NARRATION_SUPPLIER);
            this.module = module;
        }

        @Override
        public void drawIcon(DrawContext ctx, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean on = module.isEnabled();
            boolean hover = isHovered();

            int bg = on ? (hover ? 0xFF3A1F44 : 0xFF2C1834) : (hover ? 0xFF2A2630 : 0xFF1C1922);
            ctx.fill(x, y, x + w, y + h, bg);
            ctx.fill(x, y, x + 3, y + h, on ? ACCENT : 0xFF3C3744);
            if (hover) {
                int bc = 0xB0FF69B4;
                ctx.fill(x, y, x + w, y + 1, bc);
                ctx.fill(x, y + h - 1, x + w, y + h, bc);
                ctx.fill(x, y, x + 1, y + h, bc);
                ctx.fill(x + w - 1, y, x + w, y + h, bc);
            }

            ctx.drawTextWithShadow(textRenderer, module.name, x + 10, y + 7, on ? 0xFFFFFFFF : 0xFFC4BCCB);
            String desc = textRenderer.trimToWidth(module.description, w - 20);
            ctx.drawTextWithShadow(textRenderer, desc, x + 10, y + 21, 0xFF7C7284);

            String pill = on ? "ON" : "OFF";
            int pw = textRenderer.getWidth(pill) + 10;
            int pxx = x + w - pw - 8;
            ctx.fill(pxx, y + 5, pxx + pw, y + 17, on ? 0xFF2FBF71 : 0xFF45404D);
            ctx.drawTextWithShadow(textRenderer, pill, pxx + 5, y + 7, 0xFFFFFFFF);
        }
    }
}
