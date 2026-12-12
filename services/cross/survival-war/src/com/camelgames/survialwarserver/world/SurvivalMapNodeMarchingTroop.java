package com.camelgames.survialwarserver.world;

public class SurvivalMapNodeMarchingTroop extends SurvivalMapNodeTroop {

    public SurvivalMapNodeMarchingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected SurvivalMapNodeTroop newInstance(long id, long warId) {
        return new SurvivalMapNodeMarchingTroop(id, warId);
    }
}
