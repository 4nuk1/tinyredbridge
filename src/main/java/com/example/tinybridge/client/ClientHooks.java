package com.example.tinybridge.client;

import com.example.tinybridge.BridgeDir;
import net.minecraft.client.Minecraft;

/** Отделяет клиентский код (Screen) от общего, чтобы не грузить его на сервере. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openScreen(BridgeDir current) {
        Minecraft.getInstance().setScreen(new BridgeScreen(current));
    }
}
