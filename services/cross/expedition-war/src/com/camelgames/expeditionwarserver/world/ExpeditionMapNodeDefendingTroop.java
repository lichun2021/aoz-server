package com.camelgames.expeditionwarserver.world;

public class ExpeditionMapNodeDefendingTroop extends ExpeditionMapNodeTroop {

    public ExpeditionMapNodeDefendingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected ExpeditionMapNodeTroop newInstance(long id, long warId) {
        return new ExpeditionMapNodeDefendingTroop(id, warId);
    }
}
