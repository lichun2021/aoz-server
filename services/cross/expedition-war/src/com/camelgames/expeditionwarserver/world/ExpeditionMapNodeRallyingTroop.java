package com.camelgames.expeditionwarserver.world;

public class ExpeditionMapNodeRallyingTroop extends ExpeditionMapNodeTroop {

    public ExpeditionMapNodeRallyingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected ExpeditionMapNodeTroop newInstance(long id, long warId) {
        return new ExpeditionMapNodeRallyingTroop(id, warId);
    }
}
