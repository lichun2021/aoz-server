package com.camelgames.expeditionwarserver.world;

import com.camelgames.doomsdayserver.world.MapZone;

public class ExpeditionMapZone extends MapZone {

    protected ExpeditionMapZone(int index) {
        super(index);
    }

    public int x() {
        return index % (WorldExpeditionMapManager.instance.getZoneWidth());
    }

    public int y() {
        return index / (WorldExpeditionMapManager.instance.getZoneWidth());
    }
}
