package com.camelgames.doomsdayserver.world;

public class MapNodeDefendingTroop extends MapNodeTroop {

    public MapNodeDefendingTroop(long id) {
        super(id);
    }

    @Override
    protected MapNodeTroop newInstance(long id) {
        return new MapNodeDefendingTroop(id);
    }
}
