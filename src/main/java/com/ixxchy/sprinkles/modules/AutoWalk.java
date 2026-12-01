package com.ixxchy.sprinkles.modules;

/** Holds the forward key for you. */
public class AutoWalk extends Module {
    public AutoWalk() {
        super("AutoWalk", "Walks forward automatically.");
    }

    @Override
    public void onTick() { mc.options.forwardKey.setPressed(true); }

    @Override
    public void onDisable() {
        if (mc.options != null) mc.options.forwardKey.setPressed(false);
    }
}
