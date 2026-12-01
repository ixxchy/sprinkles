package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.entity.player.PlayerEntity;

import java.util.concurrent.ThreadLocalRandom;

/** Attacks the nearest player. Every "blatant" knob is a setting: slow smooth aim + low fov = subtle, 180 = snap. */
public class KillAura extends Module {
    private int wait;

    public KillAura() {
        super("KillAura", "Attacks the nearest player in range.");
        settings.put("range", 4.2);
        settings.put("rotate", 1.0);
        settings.put("autoSword", 1.0);
        settings.put("rotSpeed", 40.0);      // degrees per tick toward the target (180 = instant snap)
        settings.put("fov", 120.0);          // only targets inside this view cone
        settings.put("jitter", 2.0);         // random aim wobble in degrees
        settings.put("hitChance", 100.0);    // % of ready swings that actually go out
        settings.put("ignoreCooldown", 0.0); // swing every tick instead of waiting for the cooldown
        settings.put("attackDelay", 0.0);    // extra ticks between hits
        range("range", 1, 6); range("rotSpeed", 5, 180); range("fov", 30, 360);
        range("jitter", 0, 10); range("hitChance", 1, 100); range("attackDelay", 0, 20);
    }

    @Override
    public void onTick() {
        if (wait > 0) wait--;
        PlayerEntity target = Util.nearestTarget(num("range"));
        if (target == null) return;
        var aim = target.getBoundingBox().getCenter();
        if (Util.yawDelta(aim) > num("fov") / 2.0) return;

        if (on("autoSword")) {
            int sword = Util.findHotbar(s -> Util.nameEnds(s, "_sword"));
            if (sword >= 0) Util.select(sword);
        }
        if (on("rotate")) {
            if (num("rotSpeed") >= 180) Util.lookAt(aim);
            else Util.smoothLookAt(aim, num("rotSpeed"), num("jitter"));
            // while still turning, don't swing at thin air
            if (num("rotSpeed") < 180 && Util.yawDelta(aim) > 20) return;
        }
        if (wait > 0) return;
        if (!on("ignoreCooldown") && !Util.cooldownReady()) return;
        if (ThreadLocalRandom.current().nextDouble() * 100.0 > num("hitChance")) return;
        Util.attack(target);
        wait = (int) num("attackDelay");
    }
}
