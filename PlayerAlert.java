package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashSet;
import java.util.Set;

public class PlayerAlert extends Module {
    private final Set<String> seen = new HashSet<>();

    public PlayerAlert() { super("PlayerAlert", "Chat message when a player comes into view."); }

    @Override public void onEnable() { seen.clear(); }

    @Override
    public void onTick() {
        Set<String> now = new HashSet<>();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            String n = p.getName().getString();
            now.add(n);
            if (seen.add(n)) Util.msg(n + " entered range (" + (int) mc.player.distanceTo(p) + "m)");
        }
        seen.retainAll(now);
    }
}
