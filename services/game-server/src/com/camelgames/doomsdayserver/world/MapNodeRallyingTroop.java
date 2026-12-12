package com.camelgames.doomsdayserver.world;

public class MapNodeRallyingTroop extends MapNodeTroop {

    public MapNodeRallyingTroop(long id) {
        super(id);
    }

    @Override
    protected MapNodeTroop newInstance(long id) {
        return new MapNodeRallyingTroop(id);
    }
}
