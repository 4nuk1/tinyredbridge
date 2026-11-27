package com.example.tinybridge;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelCellSegment;
import com.dannyandson.tinyredstone.blocks.Side;
import com.example.tinybridge.client.BridgeRender;
import com.example.tinybridge.client.ClientHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Крошечный блок-передатчик: как tiny redstone block, но выдаёт сигнал 15
 * только на выбранную сторону (север/восток/юг/запад/вверх).
 */
public class BridgeCell implements IPanelCell {
    private BridgeDir dir = BridgeDir.NORTH;
    /** true = на блок подан сигнал, выход погашен (как у редстоун-факела). */
    private boolean powered = false;

    public BridgeDir getDir() { return dir; }
    public void setDir(BridgeDir d) { this.dir = d; }
    public boolean isPowered() { return powered; }

    private static final Side[] ALL_SIDES = { Side.FRONT, Side.BACK, Side.LEFT, Side.RIGHT, Side.TOP, Side.BOTTOM };

    /** Пересчитать вход: любой сигнал с сторон, кроме выходной, гасит блок. Возвращает true, если состояние изменилось. */
    public boolean updatePower(PanelCellPos cellPos) {
        Side out = TinyApi.toSide(dir);
        boolean in = false;
        for (Side side : ALL_SIDES) {
            if (side == out) continue;
            if (TinyApi.incomingPower(cellPos, side) > 0) { in = true; break; }
        }
        boolean changed = in != powered;
        powered = in;
        return changed;
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) { return updatePower(cellPos); }

    @Override
    public boolean onPlace(PanelCellPos cellPos, Player player) { updatePower(cellPos); return true; }

    @Override
    public int getWeakRsOutput(Side outputDirection) {
        return (!powered && outputDirection == TinyApi.toSide(dir)) ? 15 : 0;
    }

    @Override
    public int getStrongRsOutput(Side outputDirection) {
        return getWeakRsOutput(outputDirection);
    }

    @Override
    public boolean hasActivation() { return true; }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segment, Player player) {
        if (player.level().isClientSide()) {
            ClientHooks.openScreen(dir);
        } else {
            TinyApi.remember(player, this, cellPos);
        }
        return true;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        BridgeRender.render(poseStack, buffer, combinedLight, combinedOverlay, alpha, dir, powered);
    }

    @Override
    public CompoundTag writeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("dir", dir.ordinal());
        tag.putBoolean("powered", powered);
        return tag;
    }

    @Override
    public void readNBT(CompoundTag tag) {
        dir = BridgeDir.byIndex(tag.getInt("dir"));
        powered = tag.getBoolean("powered");
    }
}
