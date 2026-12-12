package com.camelgames.royalwarserver.world;

public class RoyalMapNodeMarchingTroop extends RoyalMapNodeTroop {

    public RoyalMapNodeMarchingTroop(long id, long warId, int battleField) {
        super(id, warId, battleField);
    }

    @Override
    protected RoyalMapNodeTroop newInstance(long id, long warId, int battleField) {
        return new RoyalMapNodeMarchingTroop(id, warId, battleField);
    }
}
