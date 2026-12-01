package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.block.Blocks;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Crosshair crystal double-tap: look at a crystal -> break it and re-place on the same obsidian in the same tick,
 * then break the new one next tick. Look at obsidian/bedrock with a crystal in hand -> places one.
 */
public class AutoDTap extends Module {
    private int cooldown;

    public AutoDTap() {
        super("AutoDTap", "Breaks the crystal you look at and instantly re-places + re-breaks it.");
        settings.put("delay", 1.0);     // ticks between actions (0 = every tick)
        settings.put("replace", 1.0);   // re-place a crystal right after breaking
        settings.put("place", 1.0);     // also place on obsidian/bedrock you look at
        settings.put("range", 4.5);
        range("delay", 0, 10); range("range", 2, 6);
    }

    @Override
    public void onTick() {
        if (cooldown > 0) { cooldown--; return; }
        HitResult hr = mc.crosshairTarget;
        if (hr == null) return;

        if (hr instanceof EntityHitResult ehr && ehr.getEntity() instanceof EndCrystalEntity c) {
            if (mc.player.distanceTo(c) > num("range")) return;
            BlockPos base = c.getBlockPos().down();
            Util.attack(c);
            if (on("replace")) placeOn(base);
            cooldown = (int) num("delay");
            return;
        }
        if (on("place") && hr instanceof BlockHitResult bhr && hr.getType() == HitResult.Type.BLOCK) {
            BlockPos b = bhr.getBlockPos();
            if (Vec3d.ofCenter(b).distanceTo(Util.eye(mc.player)) > num("range")) return;
            if (placeOn(b)) cooldown = (int) num("delay");
        }
    }

    private boolean placeOn(BlockPos b) {
        var st = mc.world.getBlockState(b);
        if (!st.isOf(Blocks.OBSIDIAN) && !st.isOf(Blocks.BEDROCK)) return false;
        if (!mc.world.getBlockState(b.up()).isAir()) return false;
        boolean off = mc.player.getOffHandStack().isOf(Items.END_CRYSTAL);
        if (!off) {
            int slot = Util.findHotbar(s -> s.isOf(Items.END_CRYSTAL));
            if (slot < 0) return false;
            Util.select(slot);
        }
        Hand hand = off ? Hand.OFF_HAND : Hand.MAIN_HAND;
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(b).add(0, 0.5, 0), Direction.UP, b, false);
        mc.interactionManager.interactBlock(mc.player, hand, hit);
        mc.player.swingHand(hand);
        return true;
    }
}
