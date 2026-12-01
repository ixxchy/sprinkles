package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashSet;
import java.util.Set;

/** Chat alert when another player comes within range (and when they leave). */
public class PlayerAlert extends Module {
    private final Set<String> inRange = new HashSet<>();

    public PlayerAlert() {
        super("PlayerAlert", "Chat alert when a player gets close.");
        settings.put("range", 64.0);
        settings.put("ignoreFriends", 1.0);
    }

    @Override
    public void onDisable() { inRange.clear(); }

    @Override
    public void onTick() {
        Set<String> now = new HashSet<>();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            String name = p.getName().getString();
            if (on("ignoreFriends") && Util.friends.contains(name.toLowerCase())) continue;
            if (mc.player.distanceTo(p) > num("range")) continue;
            now.add(name);
            if (inRange.add(name)) {
                Util.msg("§c" + name + "§f entered range (" + (int) mc.player.distanceTo(p) + "m) at "
                    + (int) p.getX() + ", " + (int) p.getY() + ", " + (int) p.getZ());
            }
        }
        for (String n : new HashSet<>(inRange)) {
            if (!now.contains(n)) { inRange.remove(n); Util.msg("§7" + n + " left range."); }
        }
    }
}
