package com.example.tinybridge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Клиент -> сервер: сменить сторону выхода у клетки, по которой последним кликнул игрок. */
public record SetDirPayload(int dir) implements CustomPacketPayload {
    public static final Type<SetDirPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TinyBridge.MOD_ID, "set_dir"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetDirPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SetDirPayload::dir,
            SetDirPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
