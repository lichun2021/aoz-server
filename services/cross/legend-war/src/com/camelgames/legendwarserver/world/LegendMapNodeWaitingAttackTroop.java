package com.camelgames.legendwarserver.world;

public class LegendMapNodeWaitingAttackTroop extends LegendMapNodeTroop {

    public LegendMapNodeWaitingAttackTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected LegendMapNodeTroop newInstance(long id, long warId) {
        return new LegendMapNodeWaitingAttackTroop(id, warId);
    }
}
