package com.camelgames.legendwarserver.world;

public class LegendMapNodeRallyingTroop extends LegendMapNodeTroop {

    public LegendMapNodeRallyingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected LegendMapNodeTroop newInstance(long id, long warId) {
        return new LegendMapNodeRallyingTroop(id, warId);
    }
}
