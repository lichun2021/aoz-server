package com.camelgames.survialwarserver.world;

public class SurvivalMapNodeWaitingAttackTroop extends SurvivalMapNodeTroop {

    public SurvivalMapNodeWaitingAttackTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected SurvivalMapNodeTroop newInstance(long id, long warId) {
        return new SurvivalMapNodeWaitingAttackTroop(id, warId);
    }
}
