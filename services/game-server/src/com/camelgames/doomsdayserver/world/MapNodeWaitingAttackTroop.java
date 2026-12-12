package com.camelgames.doomsdayserver.world;

public class MapNodeWaitingAttackTroop extends MapNodeTroop {

    public MapNodeWaitingAttackTroop(long id) {
        super(id);
    }

    @Override
    protected MapNodeTroop newInstance(long id) {
        return new MapNodeWaitingAttackTroop(id);
    }
}
