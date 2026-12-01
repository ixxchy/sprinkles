package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Simple crystal aura. Uses distance rules, not a real damage calculation. */
public class AutoCrystal extends Module {
    private int cooldown;

    public AutoCrystal() {
        super("AutoCrystal", "Places and breaks end crystals near the nearest player.");
        settings.put("range", 4.5);
        settings.put("targetRange", 8.0);
        settings.put("delay", 2.0);
        settings.put("place", 1.0);
        settings.put("break", 1.0);
        settings.put("minSelfDist", 3.0);
    }

    @Override
    public void onTick() {
        if (cooldown > 0) { cooldown--; return; }
        PlayerEntity target = Util.nearestTarget(num("targetRange"));
        if (target == null) return;

        if (on("break")) {
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof EndCrystalEntity)) continue;
                double mine = mc.player.distanceTo(e);
                if (mine > num("range") || mine < num("minSelfDist")) continue;
                if (e.distanceTo(target) > 6.0) continue;
                Util.lookAt(e.getBoundingBox().getCenter());
                Util.attack(e);
                cooldown = (int) num("delay");
                return;
            }
        }
        if (on("place")) place(target);
    }

    private void place(PlayerEntity target) {
        boolean offhand = mc.player.getOffHandStack().isOf(Items.END_CRYSTAL);
        int slot = Util.findHotbar(s -> s.isOf(Items.END_CRYSTAL));
        if (!offhand && slot < 0) return;

        BlockPos tp = target.getBlockPos();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        Vec3d me = Util.pos(mc.player);
        Vec3d eye = Util.eye(mc.player);

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 1; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos b = tp.add(dx, dy, dz);
                    BlockState st = mc.world.getBlockState(b);
                    if (!st.isOf(Blocks.OBSIDIAN) && !st.isOf(Blocks.BEDROCK)) continue;
                    if (!mc.world.getBlockState(b.up()).isAir() || !mc.world.getBlockState(b.up(2)).isAir()) continue;
                    if (eye.distanceTo(Vec3d.ofCenter(b)) > num("range")) continue;
                    Vec3d crystalPos = Vec3d.ofCenter(b.up());
                    if (me.distanceTo(crystalPos) < num("minSelfDist")) continue;
                    Box box = new Box(b.getX(), b.getY() + 1, b.getZ(), b.getX() + 1, b.getY() + 3, b.getZ() + 1);
                    if (!mc.world.getOtherEntities(null, box).isEmpty()) continue;
                    double d = crystalPos.distanceTo(Util.pos(target));
                    if (d < bestDist) { bestDist = d; best = b; }
                }
            }
        }
        if (best == null) return;

        Hand hand = offhand ? Hand.OFF_HAND : Hand.MAIN_HAND;
        if (!offhand) Util.select(slot);
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(best).add(0, 0.5, 0), Direction.UP, best, false);
        mc.interactionManager.interactBlock(mc.player, hand, hit);
        mc.player.swingHand(hand);
        cooldown = (int) num("delay");
    }
}
