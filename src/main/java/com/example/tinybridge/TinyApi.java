package com.example.tinybridge;

import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.blocks.Side;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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

    /** Клетка и панель, с которыми игрок работает в открытом окне (только сервер). */
    private record Pending(BridgeCell cell, PanelTile tile, PanelCellPos pos) {}
    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    /** Вызывается на сервере при ПКМ по клетке: запоминаем, что именно настраивает игрок. */
    public static void remember(Player player, BridgeCell cell, PanelCellPos pos) {
        PENDING.put(player.getUUID(), new Pending(cell, pos.getPanelTile(), pos));
    }

    /** Мощность входящего сигнала со стороны side (0..15). */
    public static int incomingPower(PanelCellPos pos, Side side) {
        var neighbor = pos.getNeighbor(side);
        return neighbor == null ? 0 : neighbor.getWeakRsOutput();
    }

    public static void forget(Player player) {
        PENDING.remove(player.getUUID());
    }

    /** Серверная часть: применить выбор из GUI к запомненной клетке. */
    public static void applyDir(Player player, SetDirPayload p) {
        Pending pending = PENDING.get(player.getUUID());
        if (pending == null) return;
        PanelTile tile = pending.tile();
        var level = tile.getLevel();
        if (level == null || level != player.level()) return;
        if (player.distanceToSqr(tile.getBlockPos().getCenter()) > 64) return;
        pending.cell().setDir(BridgeDir.byIndex(p.dir()));
        pending.cell().updatePower(pending.pos());
        tile.setChanged();
        BlockState state = tile.getBlockState();
        level.sendBlockUpdated(tile.getBlockPos(), state, state, 3);
        level.updateNeighborsAt(tile.getBlockPos(), state.getBlock());
    }
}
