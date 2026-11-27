package com.example.tinybridge.client;

import com.example.tinybridge.BridgeDir;
import com.example.tinybridge.SetDirPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.EnumMap;
import java.util.Map;

/** Окно выбора стороны выхода: выбранная сторона красная, остальные серые. */
public class BridgeScreen extends Screen {
    private static final int W = 40, H = 20, GAP = 4;
    private static final int GRAY = 0xFF6E6E6E, RED = 0xFFD02020;

    private final BlockPos panelPos;
    private final int cellIndex;
    private BridgeDir current;
    private final Map<BridgeDir, Button> buttons = new EnumMap<>(BridgeDir.class);

    public BridgeScreen(BlockPos panelPos, int cellIndex, BridgeDir current) {
        super(Component.translatable("gui.tinybridge.title"));
        this.panelPos = panelPos;
        this.cellIndex = cellIndex;
        this.current = current;
    }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        // крест: север сверху, юг снизу, запад слева, восток справа, "вверх" — отдельно справа
        place(BridgeDir.NORTH, cx - W / 2, cy - H - GAP - H / 2);
        place(BridgeDir.WEST, cx - W - GAP - W / 2, cy - H / 2);
        place(BridgeDir.EAST, cx + GAP + W / 2, cy - H / 2);
        place(BridgeDir.SOUTH, cx - W / 2, cy + GAP + H / 2);
        place(BridgeDir.UP, cx + W + GAP + W / 2 + 12, cy - H / 2);
    }

    private void place(BridgeDir d, int x, int y) {
        Button b = Button.builder(Component.translatable("gui.tinybridge." + d.key), btn -> select(d))
                .bounds(x, y, W, H).build();
        buttons.put(d, b);
        addRenderableWidget(b);
    }

    private void select(BridgeDir d) {
        current = d;
        PacketDistributor.sendToServer(new SetDirPayload(panelPos, cellIndex, d.ordinal()));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        g.drawCenteredString(font, title, width / 2, height / 2 - 62, 0xFFFFFF);
        // цветная рамка вокруг каждой кнопки
        for (var e : buttons.entrySet()) {
            Button b = e.getValue();
            int c = e.getKey() == current ? RED : GRAY;
            int x = b.getX(), y = b.getY();
            g.fill(x - 2, y - 2, x + b.getWidth() + 2, y, c);
            g.fill(x - 2, y + b.getHeight(), x + b.getWidth() + 2, y + b.getHeight() + 2, c);
            g.fill(x - 2, y, x, y + b.getHeight(), c);
            g.fill(x + b.getWidth(), y, x + b.getWidth() + 2, y + b.getHeight(), c);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
