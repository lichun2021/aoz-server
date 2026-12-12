package com.camelgames.legendwarserver.world;

public class LegendMapNodeDefendingTroop extends LegendMapNodeTroop {

    public LegendMapNodeDefendingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected LegendMapNodeTroop newInstance(long id, long warId) {
        return new LegendMapNodeDefendingTroop(id, warId);
    }
}
