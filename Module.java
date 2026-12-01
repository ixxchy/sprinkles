package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Map;

public abstract class Module {
    public final String name;
    public final String description;
    public final Map<String, Double> settings = new LinkedHashMap<>();
    protected final MinecraftClient mc = Util.mc;
    /** Optional explicit slider ranges {min, max}. Anything not listed is inferred by classify(). */
    public final Map<String, double[]> ranges = new HashMap<>();
    public final Set<String> toggles = new HashSet<>();
    private boolean enabled;

    protected void range(String key, double min, double max) { ranges.put(key, new double[]{min, max}); }

    /** Called once after construction: settings that start at exactly 0 or 1 become on/off switches. */
    public void classify() {
        for (Map.Entry<String, Double> e : settings.entrySet()) {
            String k = e.getKey(); double v = e.getValue();
            if (ranges.containsKey(k)) continue;
            if (k.endsWith("Hue")) ranges.put(k, new double[]{0, 360});
            else if (v == 0.0 || v == 1.0) toggles.add(k);
            else ranges.put(k, new double[]{0, Math.max(10, Math.ceil(v * 3))});
        }
    }

    protected Module(String name, String description) {
        this.name = name;
        this.description = description;
    }

    protected double num(String key) { return settings.get(key); }
    protected boolean on(String key) { return settings.get(key) > 0.5; }

    public boolean isEnabled() { return enabled; }
    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    /** NEW: called every frame from Hud.render while the module is on. */
    public void onRender(DrawContext ctx, float tickDelta) {}
}
