package com.camelgames.doomsdayserver.world;

public class MapNodeMarchingTroop extends MapNodeTroop {

    public MapNodeMarchingTroop(long id) {
        super(id);
    }

    @Override
    protected MapNodeTroop newInstance(long id) {
        return new MapNodeMarchingTroop(id);
    }
}
