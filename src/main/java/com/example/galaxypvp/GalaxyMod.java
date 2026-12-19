package com.example.galaxypvp;

import com.example.galaxypvp.modules.*;
import com.example.galaxypvp.ui.GalaxyMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class GalaxyMod implements ClientModInitializer {
    public static final String MOD_ID = "galaxypvp";
    public static final ModConfig CONFIG = new ModConfig();

    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        CONFIG.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.galaxypvp.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new GalaxyMenuScreen());
                } else if (client.currentScreen instanceof GalaxyMenuScreen) {
                    client.setScreen(null);
                }
            }

            if (client.player == null || client.world == null) return;

            AutoTotemModule.tick(client);
            AutoCrystalModule.tick(client);
            AnchorMacroModule.tick(client);
            CrystalBotManager.tick(client);
        });
    }
}
