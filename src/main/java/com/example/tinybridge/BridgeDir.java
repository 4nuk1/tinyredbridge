package com.example.tinybridge;

/** Выбираемые стороны выхода. Заданы в системе координат панели (север = вперёд). */
public enum BridgeDir {
    NORTH("north"), EAST("east"), SOUTH("south"), WEST("west"), UP("up");

    public final String key;

    BridgeDir(String key) { this.key = key; }

    public static BridgeDir byIndex(int i) {
        BridgeDir[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}
