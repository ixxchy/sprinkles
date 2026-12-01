package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;

/** Axe to break a raised shield (stun), then mace smash while falling. */
public class AutoStunSlam extends Module {
    private double peakY;

    public AutoStunSlam() {
        super("AutoStunSlam", "Axe-stuns shielding players, then mace-slams while you fall.");
        settings.put("range", 4.5);
        settings.put("minFall", 1.5);
    }

    @Override
    public void onEnable() {
        peakY = mc.player.getY();
    }

    @Override
    public void onTick() {
        double y = mc.player.getY();
        peakY = mc.player.isOnGround() ? y : Math.max(peakY, y);
        double fallen = peakY - y;

        PlayerEntity target = Util.nearestTarget(num("range"));
        if (target == null) return;
        Util.lookAt(target.getBoundingBox().getCenter());

        if (target.isBlocking()) {
            int axe = Util.findHotbar(s -> Util.nameEnds(s, "_axe"));
            if (axe >= 0 && Util.cooldownReady()) {
                Util.select(axe);
                Util.attack(target);
            }
            return;
        }

        if (!mc.player.isOnGround() && fallen >= num("minFall")) {
            int mace = Util.findHotbar(s -> s.isOf(Items.MACE));
            if (mace >= 0) {
                Util.select(mace);
                Util.attack(target);
            }
        }
    }
}
