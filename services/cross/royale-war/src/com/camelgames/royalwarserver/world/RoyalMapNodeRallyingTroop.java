package com.camelgames.royalwarserver.world;

public class RoyalMapNodeRallyingTroop extends RoyalMapNodeTroop {

    public RoyalMapNodeRallyingTroop(long id, long warId, int battleField) {
        super(id, warId, battleField);
    }

    @Override
    protected RoyalMapNodeTroop newInstance(long id, long warId, int battleField) {
        return new RoyalMapNodeRallyingTroop(id, warId, battleField);
    }
}
