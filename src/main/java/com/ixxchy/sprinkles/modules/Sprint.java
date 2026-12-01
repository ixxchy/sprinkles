package com.ixxchy.sprinkles.modules;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", "Always sprint while moving forward.");
    }

    @Override
    public void onTick() {
        if (mc.options.forwardKey.isPressed()) mc.player.setSprinting(true);
    }
}
