package com.ixxchy.sprinkles.modules;

public class AutoWalk extends Module {
    public AutoWalk() { super("AutoWalk", "Holds forward for you."); }
    @Override public void onTick() { mc.options.forwardKey.setPressed(true); }
    @Override public void onDisable() { mc.options.forwardKey.setPressed(false); }
}
