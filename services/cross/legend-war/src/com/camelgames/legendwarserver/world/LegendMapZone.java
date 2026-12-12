package com.camelgames.legendwarserver.world;

import com.camelgames.doomsdayserver.world.MapZone;

public class LegendMapZone extends MapZone {

    protected LegendMapZone(int index) {
        super(index);
    }

    public int x() {
        return index % (WorldLegendMapManager.instance.getZoneWidth());
    }

    public int y() {
        return index / (WorldLegendMapManager.instance.getZoneWidth());
    }
}
