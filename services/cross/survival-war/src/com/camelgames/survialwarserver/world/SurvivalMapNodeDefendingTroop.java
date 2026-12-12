package com.camelgames.survialwarserver.world;

public class SurvivalMapNodeDefendingTroop extends SurvivalMapNodeTroop {

    public SurvivalMapNodeDefendingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected SurvivalMapNodeTroop newInstance(long id, long warId) {
        return new SurvivalMapNodeDefendingTroop(id, warId);
    }
}
