package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Draw;
import com.ixxchy.sprinkles.Projection;
import com.ixxchy.sprinkles.Util;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.List;

/**
 * Box ESP that draws through walls (it's 2D, so there's no depth test).
 * Tune everything with: .set esp <setting> <value>
 */
public class ESP extends Module {
    public static final List<Box> storage = new ArrayList<>();
    private int timer;

    public ESP() {
        super("ESP", "Boxes, names and health through walls.");
        settings.put("players", 1.0);
        settings.put("hostiles", 0.0);
        settings.put("passives", 0.0);
        settings.put("items", 0.0);
        settings.put("storage", 1.0);
        settings.put("range", 128.0);
        settings.put("style", 1.0);        // 0 = full box, 1 = corners only
        settings.put("fill", 1.0);         // translucent fill
        settings.put("names", 1.0);
        settings.put("distance", 1.0);
        settings.put("healthBar", 1.0);
        settings.put("boxScale", 1.0);     // 0.5-2.0 : grow / shrink the ESP box
        settings.put("outlineWidth", 1.0); // 1-4 px
        settings.put("fillAlpha", 40.0);   // 0-255
        settings.put("storageScale", 1.0); // chest box size
        range("boxScale", 0.5, 2.0); range("outlineWidth", 1, 4); range("fillAlpha", 0, 255);
        range("storageScale", 0.5, 2.0); range("range", 16, 512);
        settings.put("rainbow", 0.0);      // animated colours instead of the hues below
        settings.put("playerHue", 345.0);  // 0-360
        settings.put("hostileHue", 0.0);
        settings.put("passiveHue", 120.0);
        settings.put("itemHue", 50.0);
        settings.put("storageHue", 200.0);
        settings.put("friendHue", 130.0);
    }

    private int color(String hueKey, double idx) {
        return on("rainbow") ? Draw.rainbow(idx * 12, 60, 255) : Draw.rgb((float) num(hueKey), 255);
    }

    @Override
    public void onTick() {
        if (!on("storage") || ++timer < 20) return;
        timer = 0;
        storage.clear();
        int radius = mc.options.getViewDistance().getValue();
        ChunkPos c = mc.player.getChunkPos();
        double range = num("range");
        Vec3d me = Util.pos(mc.player);
        for (int cx = c.x - radius; cx <= c.x + radius; cx++)
            for (int cz = c.z - radius; cz <= c.z + radius; cz++) {
                WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (!BaseFinder.isStorage(be)) continue;
                    if (be.getPos().toCenterPos().distanceTo(me) > range) continue;
                    storage.add(new Box(be.getPos()));
                }
            }
    }

    @Override
    public void onRender(DrawContext ctx, float tickDelta) {
        TextRenderer tr = mc.textRenderer;
        double range = num("range");
        int i = 0;

        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !e.isAlive()) continue;
            if (mc.player.distanceTo(e) > range) continue;

            int col; String name; boolean friend = false;
            if (e instanceof PlayerEntity p) {
                if (!on("players") || p.isSpectator()) continue;
                friend = Util.friends.contains(p.getName().getString().toLowerCase());
                col = friend ? color("friendHue", i) : color("playerHue", i);
                name = p.getName().getString();
            } else if (e instanceof HostileEntity) {
                if (!on("hostiles")) continue;
                col = color("hostileHue", i); name = e.getType().getName().getString();
            } else if (e instanceof LivingEntity) {
                if (!on("passives")) continue;
                col = color("passiveHue", i); name = e.getType().getName().getString();
            } else if (e instanceof ItemEntity ie) {
                if (!on("items")) continue;
                col = color("itemHue", i);
                name = ie.getStack().getName().getString() + " x" + ie.getStack().getCount();
            } else continue;
            i++;

            Vec3d off = e.getLerpedPos(tickDelta).subtract(Util.pos(e));
            draw(ctx, tr, scale(e.getBoundingBox().offset(off), num("boxScale")), col, name, mc.player.distanceTo(e),
                 e instanceof LivingEntity le ? le : null);
        }

        if (on("storage"))
            for (Box b : storage) {
                double d = b.getCenter().distanceTo(Projection.eye());
                if (d > range) continue;
                draw(ctx, tr, scale(b, num("storageScale")), color("storageHue", i++), null, (float) d, null);
            }
    }

    private static Box scale(Box b, double f) {
        if (f == 1.0) return b;
        Vec3d c = b.getCenter();
        double hx = b.getLengthX() / 2 * f, hy = b.getLengthY() / 2 * f, hz = b.getLengthZ() / 2 * f;
        return new Box(c.x - hx, c.y - hy, c.z - hz, c.x + hx, c.y + hy, c.z + hz);
    }

    private void draw(DrawContext ctx, TextRenderer tr, Box b, int col, String name, float dist, LivingEntity le) {
        double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
        for (int k = 0; k < 8; k++) {
            Vec3d corner = new Vec3d((k & 1) == 0 ? b.minX : b.maxX, (k & 2) == 0 ? b.minY : b.maxY, (k & 4) == 0 ? b.minZ : b.maxZ);
            double[] p = Projection.project(corner);
            if (p == null) return;
            minX = Math.min(minX, p[0]); maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]);
        }
        int x1 = (int) minX, y1 = (int) minY, x2 = (int) maxX, y2 = (int) maxY;
        if (x2 < 0 || y2 < 0 || x1 > Projection.width() || y1 > Projection.height()) return;

        if (on("fill")) ctx.fill(x1, y1, x2, y2, Draw.withAlpha(col, (int) num("fillAlpha")));
        if (num("style") < 0.5) {
            Draw.outline(ctx, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFF000000);
            for (int k = 0; k < (int) num("outlineWidth"); k++) Draw.outline(ctx, x1 + k, y1 + k, x2 - k, y2 - k, col);
        } else {
            for (int k = 0; k < (int) num("outlineWidth"); k++) Draw.corners(ctx, x1 + k, y1 + k, x2 - k, y2 - k, col);
        }

        if (le != null && on("healthBar")) {
            float hp = Math.max(0, Math.min(1, (le.getHealth() + le.getAbsorptionAmount()) / le.getMaxHealth()));
            int bh = y2 - y1;
            ctx.fill(x1 - 5, y1 - 1, x1 - 2, y2 + 1, 0xA0000000);
            ctx.fill(x1 - 4, y2 - (int) (bh * hp), x1 - 3, y2, Draw.lerpColor(0xFFFF3030, 0xFF30FF60, hp));
        }

        if (name != null && on("names")) {
            String t = on("distance") ? name + " " + (int) dist + "m" : name;
            Draw.label(ctx, tr, t, (x1 + x2) / 2, y1 - 14, col);
        } else if (name == null && on("distance")) {
            Draw.label(ctx, tr, (int) dist + "m", (x1 + x2) / 2, y1 - 14, col);
        }
    }
}
