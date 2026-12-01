package com.ixxchy.sprinkles.modules;

import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    private int wait;
    public AutoTotem() {
        super("AutoTotem", "Keeps a totem in your offhand.");
        settings.put("health", 36.0); // swap when health + absorption <= this (36 = always)
        settings.put("delay", 0.0);   // ticks to wait before swapping (0 = instant, 20 = 1s)
        range("health", 1, 36); range("delay", 0, 20);
    }

    @Override
    public void onTick() {
        if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen)) return;
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) { wait = 0; return; }
        if (mc.player.getHealth() + mc.player.getAbsorptionAmount() > num("health")) { wait = 0; return; }
        if (wait < (int) num("delay")) { wait++; return; }
        wait = 0;

        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                int slot = i < 9 ? i + 36 : i;
                // button 40 = swap with the offhand
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, mc.player);
                return;
            }
        }
    }
}
