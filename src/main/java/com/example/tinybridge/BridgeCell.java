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

    public BridgeDir getDir() { return dir; }
    public void setDir(BridgeDir d) { this.dir = d; }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) { return false; }

    @Override
    public boolean onPlace(PanelCellPos cellPos, Player player) { return true; }

    @Override
    public int getWeakRsOutput(Side outputDirection) {
        return outputDirection == TinyApi.toSide(dir) ? 15 : 0;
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
            TinyApi.remember(player, this, cellPos.getPanelTile());
        }
        return true;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        BridgeRender.render(poseStack, buffer, combinedLight, combinedOverlay, alpha, dir);
    }

    @Override
    public CompoundTag writeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("dir", dir.ordinal());
        return tag;
    }

    @Override
    public void readNBT(CompoundTag tag) {
        dir = BridgeDir.byIndex(tag.getInt("dir"));
    }
}
