package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

public class Triggerbot extends Module {
    private int wait;

    public Triggerbot() {
        super("Triggerbot", "Attacks when your crosshair is on a player.");
        settings.put("delay", 0.0);
        settings.put("ignoreCooldown", 0.0);
        range("delay", 0, 20);
    }

    @Override
    public void onTick() {
        if (wait > 0) { wait--; return; }
        if (!(mc.crosshairTarget instanceof EntityHitResult ehr) || !(ehr.getEntity() instanceof PlayerEntity p)) return;
        if (Util.friends.contains(p.getName().getString().toLowerCase())) return;
        if (!on("ignoreCooldown") && !Util.cooldownReady()) return;
        Util.attack(p);
        wait = (int) num("delay");
    }
}
