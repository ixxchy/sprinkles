package com.ixxchy.sprinkles.modules;

import com.ixxchy.sprinkles.Util;
import net.minecraft.component.DataComponentTypes;

/** Eats food from the hotbar when hungry, then switches back to the previous slot. */
public class AutoEat extends Module {
    private boolean eating;
    private int prevSlot;
    private int grace;

    public AutoEat() {
        super("AutoEat", "Eats food from your hotbar when hungry.");
        settings.put("hunger", 14.0);
    }

    @Override
    public void onDisable() { stop(); }

    private void stop() {
        if (!eating) return;
        eating = false;
        mc.options.useKey.setPressed(false);
        if (mc.player != null) Util.select(prevSlot);
    }

    @Override
    public void onTick() {
        int food = mc.player.getHungerManager().getFoodLevel();
        if (!eating) {
            if (food > num("hunger") || mc.player.isUsingItem()) return;
            int slot = Util.findHotbar(s -> s.contains(DataComponentTypes.FOOD));
            if (slot < 0) return;
            prevSlot = mc.player.getInventory().getSelectedSlot();
            Util.select(slot);
            mc.options.useKey.setPressed(true);
            eating = true;
            grace = 5;
        } else {
            if (grace > 0) { grace--; return; }
            if (!mc.player.isUsingItem() || food >= 20) stop();
        }
    }
}
