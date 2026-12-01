package com.ixxchy.sprinkles.modules;

/** Zooms in by lowering your FOV setting; restores it when turned off. */
public class Zoom extends Module {
    private int saved = 70;

    public Zoom() {
        super("Zoom", "Zoom in (lowers FOV, restores on disable).");
        settings.put("fov", 30.0);
    }

    @Override
    public void onEnable() {
        saved = mc.options.getFov().getValue();
    }

    @Override
    public void onTick() {
        mc.options.getFov().setValue((int) Math.max(30, Math.min(110, num("fov"))));
    }

    @Override
    public void onDisable() {
        if (mc.options != null) mc.options.getFov().setValue(saved);
    }
}
