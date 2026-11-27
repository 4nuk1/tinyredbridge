package com.example.tinybridge.client;

import com.example.tinybridge.BridgeDir;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Отделяет клиентский код (Screen) от общего, чтобы не грузить его на сервере. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openScreen(BlockPos panelPos, int cellIndex, BridgeDir current) {
        Minecraft.getInstance().setScreen(new BridgeScreen(panelPos, cellIndex, current));
    }
}
