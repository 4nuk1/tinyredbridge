package com.example.tinybridge;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.blocks.Side;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * ВСЁ, что зависит от внутреннего API Tiny Redstone, собрано здесь и в BridgeCell.
 * Если сборка упадёт из-за несовпадения сигнатур — править нужно только эти два файла.
 */
public final class TinyApi {
    private TinyApi() {}

    /** Привязка предмета к клетке (аналог регистрации у TinyCreate / Tiny Gates). */
    public static void registerCell() {
        PanelBlock.registerPanelCell(BridgeCell.class, TinyBridge.TINY_BRIDGE.get());
    }

    /** Соответствие выбранной стороны панели и Side клетки. */
    public static Side toSide(BridgeDir dir) {
        return switch (dir) {
            case NORTH -> Side.FRONT;
            case SOUTH -> Side.BACK;
            case EAST -> Side.RIGHT;
            case WEST -> Side.LEFT;
            case UP -> Side.TOP;
        };
    }

    /** Серверная часть: применить выбор из GUI к клетке. */
    public static void applyDir(Player player, SetDirPayload p) {
        var level = player.level();
        if (!level.isLoaded(p.panelPos())) return;
        if (player.distanceToSqr(p.panelPos().getCenter()) > 64) return;
        if (!(level.getBlockEntity(p.panelPos()) instanceof PanelTile tile)) return;
        IPanelCell cell = tile.getCell(p.cellIndex());
        if (!(cell instanceof BridgeCell bridge)) return;
        bridge.setDir(BridgeDir.byIndex(p.dir()));
        tile.setChanged();
        BlockState state = tile.getBlockState();
        level.sendBlockUpdated(p.panelPos(), state, state, 3);
        level.updateNeighborsAt(p.panelPos(), state.getBlock());
    }

    /** Индекс клетки на панели, по которому сервер потом её найдёт. */
    public static int indexOf(PanelCellPos pos) {
        return pos.getIndex();
    }
}
