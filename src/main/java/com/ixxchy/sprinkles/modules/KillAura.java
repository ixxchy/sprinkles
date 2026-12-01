package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.entity.player.PlayerEntity;

public class KillAura extends Module {
    public KillAura() {
        super("KillAura", "Attacks the nearest player in range.");
        settings.put("range", 4.2);
        settings.put("rotate", 1.0);
        settings.put("autoSword", 1.0);
    }

    @Override
    public void onTick() {
        PlayerEntity target = Util.nearestTarget(num("range"));
        if (target == null) return;

        if (on("autoSword")) {
            int sword = Util.findHotbar(s -> Util.nameEnds(s, "_sword"));
            if (sword >= 0) Util.select(sword);
        }
        if (on("rotate")) Util.lookAt(target.getBoundingBox().getCenter());
        if (Util.cooldownReady()) Util.attack(target);
    }
}
