package com.niveleslocos.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.niveleslocos.Net;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class NivelesClient implements ClientModInitializer {
    public static KeyMapping OPEN;

    @Override
    public void onInitializeClient() {
        OPEN = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nivelesmod.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.nivelesmod"));

        ClientPlayNetworking.registerGlobalReceiver(Net.SyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientData.set(payload.data())));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN.consumeClick()) {
                if (client.screen == null && client.player != null) {
                    client.setScreen(new SkillScreen());
                }
            }
        });
    }
}
