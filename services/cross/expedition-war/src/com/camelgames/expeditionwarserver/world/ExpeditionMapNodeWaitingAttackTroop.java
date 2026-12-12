package com.camelgames.expeditionwarserver.world;

public class ExpeditionMapNodeWaitingAttackTroop extends ExpeditionMapNodeTroop {

    public ExpeditionMapNodeWaitingAttackTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected ExpeditionMapNodeTroop newInstance(long id, long warId) {
        return new ExpeditionMapNodeWaitingAttackTroop(id, warId);
    }
}
