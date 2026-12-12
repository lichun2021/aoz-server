package com.camelgames.legendwarserver.world;

public class LegendMapNodeMarchingTroop extends LegendMapNodeTroop {

    public LegendMapNodeMarchingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected LegendMapNodeTroop newInstance(long id, long warId) {
        return new LegendMapNodeMarchingTroop(id, warId);
    }
}
