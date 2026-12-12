package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.world.MapZone;

public class RoyalMapZone extends MapZone {
    protected RoyalMapZone(int index) {
        super(index);
    }

    public int x() {
        return index % (WorldRoyalMapManager.instance.getZoneWidth());
    }

    public int y() {
        return index / (WorldRoyalMapManager.instance.getZoneWidth());
    }

    public static int zoneXYToIndex(int zoneX, int zoneY) {
        return zoneY * WorldRoyalMapManager.instance.getZoneWidth() + zoneX;
    }
}
