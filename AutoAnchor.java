package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Place anchor -> charge with glowstone -> detonate. Does nothing in the Nether (anchors don't explode there). */
public class AutoAnchor extends Module {
    private int cooldown;

    public AutoAnchor() {
        super("AutoAnchor", "Places, charges and detonates respawn anchors near the nearest player.");
        settings.put("range", 4.5);
        settings.put("targetRange", 8.0);
        settings.put("delay", 3.0);
        settings.put("minSelfDist", 3.0);
        settings.put("safe", 1.0);        // never place/charge/blow up while you are too close or too low
        settings.put("safeHealth", 8.0);  // health+absorption needed to act in safe mode
        range("safeHealth", 1, 36); range("delay", 0, 20);
    }

    @Override
    public void onTick() {
        if (cooldown > 0) { cooldown--; return; }
        if (mc.world.getRegistryKey() == World.NETHER) return;

        PlayerEntity target = Util.nearestTarget(num("targetRange"));
        if (target == null) return;

        if (on("safe") && mc.player.getHealth() + mc.player.getAbsorptionAmount() < num("safeHealth")) return;

        BlockPos tp = target.getBlockPos();
        Vec3d eye = Util.eye(mc.player);
        BlockPos anchor = null;

        for (int dx = -3; dx <= 3 && anchor == null; dx++) {
            for (int dy = -1; dy <= 3 && anchor == null; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos b = tp.add(dx, dy, dz);
                    if (mc.world.getBlockState(b).isOf(Blocks.RESPAWN_ANCHOR)
                        && eye.distanceTo(Vec3d.ofCenter(b)) <= num("range")) {
                        anchor = b;
                        break;
                    }
                }
            }
        }

        if (anchor != null) {
            if (on("safe") && Util.pos(mc.player).distanceTo(Vec3d.ofCenter(anchor)) < num("minSelfDist")) return;
            int charges = mc.world.getBlockState(anchor).get(RespawnAnchorBlock.CHARGES);
            if (charges == 0) {
                int glow = Util.findHotbar(s -> s.isOf(Items.GLOWSTONE));
                if (glow < 0) return;
                Util.select(glow);
            } else {
                if (mc.player.getOffHandStack().isOf(Items.GLOWSTONE)) return; // would charge instead of exploding
                int other = Util.findHotbar(s -> !s.isOf(Items.GLOWSTONE));
                if (other < 0) return;
                Util.select(other);
            }
            interact(anchor, Direction.UP);
            return;
        }

        int anchorSlot = Util.findHotbar(s -> s.isOf(Items.RESPAWN_ANCHOR));
        if (anchorSlot < 0) return;

        Vec3d me = Util.pos(mc.player);
        BlockPos bestPlace = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx == 0 && dz == 0) continue;
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos p = tp.add(dx, dy, dz);
                    if (!mc.world.getBlockState(p).isAir()) continue;
                    if (mc.world.getBlockState(p.down()).isAir()) continue;
                    if (eye.distanceTo(Vec3d.ofCenter(p)) > num("range")) continue;
                    if (me.distanceTo(Vec3d.ofCenter(p)) < num("minSelfDist")) continue;
                    double d = Vec3d.ofCenter(p).distanceTo(Util.pos(target));
                    if (d < bestDist) { bestDist = d; bestPlace = p; }
                }
            }
        }
        if (bestPlace == null) return;

        Util.select(anchorSlot);
        interact(bestPlace.down(), Direction.UP);
    }

    private void interact(BlockPos pos, Direction face) {
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos).add(0, 0.5, 0), face, pos, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.player.swingHand(Hand.MAIN_HAND);
        cooldown = (int) num("delay");
    }
}
