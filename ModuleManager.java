package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> modules = new ArrayList<>();

    private ModuleManager() {}

    public static void init() {
        modules.add(new BaseFinder());
        modules.add(new ESP());
        modules.add(new Tracers());
        modules.add(new Radar());
        modules.add(new Triggerbot());
        modules.add(new AutoDTap());
        modules.add(new PlayerAlert());
        modules.add(new AutoWalk());
        modules.add(new Coords());
        modules.add(new KillAura());
        modules.add(new AutoTotem());
        modules.add(new AutoCrystal());
        modules.add(new AutoAnchor());
        modules.add(new AutoLunge());
        modules.add(new AutoStunSlam());
        modules.add(new Sprint());
        modules.add(new Fullbright());
        for (Module m : modules) m.classify();
    }

    public static Module get(String name) {
        for (Module m : modules) if (m.name.equalsIgnoreCase(name)) return m;
        return null;
    }

    public static void tick() {
        if (Util.mc.player == null || Util.mc.world == null) return;
        for (Module m : modules) {
            if (!m.isEnabled()) continue;
            try {
                m.onTick();
            } catch (Exception e) {
                m.setEnabled(false);
                Util.msg(m.name + " crashed and was turned off: " + e);
            }
        }
    }
}
