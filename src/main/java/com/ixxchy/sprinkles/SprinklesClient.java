package com.ixxchy.sprinkles;

import com.ixxchy.sprinkles.gui.ModuleScreen;
import com.ixxchy.sprinkles.modules.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.lwjgl.glfw.GLFW;

public class SprinklesClient implements ClientModInitializer {
    private static boolean wasDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Right Ctrl opens/closes the module menu
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
            if (down && !wasDown) {
                if (client.currentScreen == null) client.setScreen(new ModuleScreen());
                else if (client.currentScreen instanceof ModuleScreen) client.setScreen(null);
            }
            wasDown = down;

            ModuleManager.tick();
        });
        HudRenderCallback.EVENT.register(Hud::render);
        ClientSendMessageEvents.ALLOW_CHAT.register(Commands::handle);
    }
}
