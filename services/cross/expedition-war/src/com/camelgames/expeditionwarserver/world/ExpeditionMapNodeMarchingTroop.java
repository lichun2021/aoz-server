package com.camelgames.expeditionwarserver.world;

public class ExpeditionMapNodeMarchingTroop extends ExpeditionMapNodeTroop {

    public ExpeditionMapNodeMarchingTroop(long id, long warId) {
        super(id, warId);
    }

    @Override
    protected ExpeditionMapNodeTroop newInstance(long id, long warId) {
        return new ExpeditionMapNodeMarchingTroop(id, warId);
    }
}
