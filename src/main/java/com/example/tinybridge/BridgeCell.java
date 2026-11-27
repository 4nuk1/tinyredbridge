package com.example.tinybridge;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelCellSegment;
import com.dannyandson.tinyredstone.blocks.Side;
import com.example.tinybridge.client.BridgeRender;
import com.example.tinybridge.client.ClientHooks;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.Direction;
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
    /** Реальная сторона выхода в системе координат панели (получена из мирового направления dir). */
    private Side outSide = null;

    public BridgeDir getDir() { return dir; }
    public void setDir(BridgeDir d) { this.dir = d; }
    public boolean isPowered() { return powered; }

    /** Выходная сторона панели: либо вычисленная из мирового направления, либо запасной вариант. */
    public Side getOutSide() { return outSide != null ? outSide : TinyApi.toSide(dir); }

    /** Перевести мировое направление (С/В/Ю/З/вверх) в сторону панели с учётом её поворота и положения. */
    public void resolve(PanelTile tile) {
        if (tile == null) return;
        Direction d = switch (dir) {
            case NORTH -> Direction.NORTH;
            case EAST -> Direction.EAST;
            case SOUTH -> Direction.SOUTH;
            case WEST -> Direction.WEST;
            case UP -> Direction.UP;
        };
        Side s = tile.getSideFromDirection(d);
        if (s != null) outSide = s;
    }

    private static final Side[] INPUT_SIDES = { Side.FRONT, Side.BACK, Side.LEFT, Side.RIGHT };

    /** Пересчитать вход: любой сигнал с сторон, кроме выходной, гасит блок. Возвращает true, если состояние изменилось. */
    public boolean updatePower(PanelCellPos cellPos) {
        resolve(cellPos.getPanelTile());
        Side out = getOutSide();
        boolean in = false;
        for (Side side : INPUT_SIDES) {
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
        return (!powered && outputDirection == getOutSide()) ? 15 : 0;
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
        BridgeRender.render(poseStack, buffer, combinedLight, combinedOverlay, alpha, getOutSide(), powered);
    }

    @Override
    public CompoundTag writeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("dir", dir.ordinal());
        tag.putBoolean("powered", powered);
        if (outSide != null) tag.putString("outSide", outSide.name());
        return tag;
    }

    @Override
    public void readNBT(CompoundTag tag) {
        dir = BridgeDir.byIndex(tag.getInt("dir"));
        powered = tag.getBoolean("powered");
        outSide = null;
        if (tag.contains("outSide")) {
            try { outSide = Side.valueOf(tag.getString("outSide")); } catch (IllegalArgumentException ignored) {}
        }
    }
}
