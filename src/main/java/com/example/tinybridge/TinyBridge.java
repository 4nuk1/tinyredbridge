package com.example.tinybridge;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TinyBridge.MOD_ID)
public class TinyBridge {
    public static final String MOD_ID = "tinybridge";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredItem<Item> TINY_BRIDGE = ITEMS.registerSimpleItem("tiny_bridge");

    public TinyBridge(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::registerPayloads);
        modBus.addListener(this::addToTab);
    }

    private void commonSetup(FMLCommonSetupEvent e) {
        e.enqueueWork(TinyApi::registerCell);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent e) {
        e.registrar("1").playToServer(SetDirPayload.TYPE, SetDirPayload.CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> TinyApi.applyDir(ctx.player(), payload)));
    }

    private void addToTab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) e.accept(TINY_BRIDGE);
    }
}
