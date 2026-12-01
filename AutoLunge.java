package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.entity.player.PlayerEntity;

/** Experimental: spear attack aura that keeps you sprinting at the target. */
public class AutoLunge extends Module {
    public AutoLunge() {
        super("AutoLunge", "Sprints and attacks with a spear when a player is in range.");
        settings.put("range", 4.5);
        settings.put("rotate", 1.0);
    }

    @Override
    public void onTick() {
        int spear = Util.findHotbar(s -> Util.nameEnds(s, "_spear"));
        if (spear < 0) return;

        PlayerEntity target = Util.nearestTarget(num("range"));
        if (target == null) return;

        Util.select(spear);
        mc.player.setSprinting(true);
        if (on("rotate")) Util.lookAt(target.getBoundingBox().getCenter());
        if (Util.cooldownReady()) Util.attack(target);
    }
}
