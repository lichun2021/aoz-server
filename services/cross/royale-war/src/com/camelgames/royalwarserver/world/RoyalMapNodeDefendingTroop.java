package com.camelgames.royalwarserver.world;

public class RoyalMapNodeDefendingTroop extends RoyalMapNodeTroop{

    public RoyalMapNodeDefendingTroop(long id, long warId, int battleField) {
        super(id, warId, battleField);
    }

    @Override
    protected RoyalMapNodeTroop newInstance(long id, long warId, int battleField) {
        return new RoyalMapNodeDefendingTroop(id, warId, battleField);
    }
}
