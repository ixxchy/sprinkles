package com.ixxchy.sprinkles;

import com.ixxchy.sprinkles.modules.BaseFinder;
import com.ixxchy.sprinkles.modules.Module;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.minecraft.util.math.ChunkPos;

import java.util.Map;

/** Type commands in chat starting with a dot, e.g. ".toggle killaura". */
public final class Commands {
    private Commands() {}

    /** Returns true if the message should be sent to the server as normal chat. */
    public static boolean handle(String raw) {
        if (!raw.startsWith(".")) return true;
        String[] a = raw.substring(1).trim().split("\\s+");
        String cmd = a[0].toLowerCase();

        switch (cmd) {
            case "help" -> {
                Util.msg(".list | .toggle <module> (or .t) | .settings <module> | .set <module> <setting> <value>");
                Util.msg(".friend add/remove <name> | .bases");
            }
            case "list" -> {
                for (Module m : ModuleManager.modules) {
                    Util.msg((m.isEnabled() ? "\u00a7a[ON] " : "\u00a77[off] ") + "\u00a7f" + m.name + " - " + m.description);
                }
            }
            case "toggle", "t" -> {
                Module m = a.length > 1 ? ModuleManager.get(a[1]) : null;
                if (m == null) { Util.msg("Unknown module. Use .list"); break; }
                m.toggle();
                Util.msg(m.name + (m.isEnabled() ? " \u00a7aenabled" : " \u00a7cdisabled"));
            }
            case "settings" -> {
                Module m = a.length > 1 ? ModuleManager.get(a[1]) : null;
                if (m == null) { Util.msg("Unknown module. Use .list"); break; }
                if (m.settings.isEmpty()) Util.msg(m.name + " has no settings.");
                m.settings.forEach((k, v) -> Util.msg(k + " = " + v));
            }
            case "set" -> {
                Module m = a.length > 3 ? ModuleManager.get(a[1]) : null;
                if (m == null || !m.settings.containsKey(a[2])) { Util.msg("Usage: .set <module> <setting> <value>"); break; }
                try {
                    m.settings.put(a[2], Double.parseDouble(a[3]));
                    Util.msg(m.name + "." + a[2] + " = " + a[3]);
                } catch (NumberFormatException e) {
                    Util.msg("Value must be a number (use 1 for on, 0 for off).");
                }
            }
            case "friend" -> {
                if (a.length < 3) { Util.msg("Usage: .friend add/remove <name>"); break; }
                if (a[1].equalsIgnoreCase("add")) Util.friends.add(a[2].toLowerCase());
                else Util.friends.remove(a[2].toLowerCase());
                Util.msg("Friends: " + Util.friends);
            }
            case "bases" -> {
                if (BaseFinder.flagged.isEmpty()) Util.msg("Nothing flagged. Is BaseFinder on?");
                for (Map.Entry<ChunkPos, Integer> e : BaseFinder.flagged.entrySet()) {
                    ChunkPos p = e.getKey();
                    Util.msg((p.getStartX() + 8) + ", " + (p.getStartZ() + 8) + " (" + e.getValue() + " blocks)");
                }
            }
            default -> Util.msg("Unknown command. Try .help");
        }
        return false;
    }
}
