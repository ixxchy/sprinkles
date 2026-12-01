package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class Module {
    public final String name;
    public final String description;
    public final Map<String, Double> settings = new LinkedHashMap<>();
    protected final MinecraftClient mc = Util.mc;
    private boolean enabled;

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
