package com.camelgames.royalwarserver.world;

public class RoyalMapNodeWaitingAttackTroop extends RoyalMapNodeTroop {

    public RoyalMapNodeWaitingAttackTroop(long id, long warId, int battleField) {
        super(id, warId, battleField);
    }

    @Override
    protected RoyalMapNodeTroop newInstance(long id, long warId, int battleField) {
        return new RoyalMapNodeWaitingAttackTroop(id, warId, battleField);
    }
}
