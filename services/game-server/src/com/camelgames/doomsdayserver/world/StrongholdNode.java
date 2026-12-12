package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class StrongholdNode extends AllianceMapNode {
    public StrongholdNode(long nodeId, long allianceId, long buildingId) {
        super(nodeId, allianceId, buildingId, GlobalType.mapAllianceStronghold.getId());
    }

    @Override
    protected WorldEntity copyTo() {
        StrongholdNode obj = new StrongholdNode(id, allianceId, buildingId);
        obj.copyFrom(this);
        return obj;
    }

    public boolean isProtect(MapNode node) {
        return this.getViewRect().isIntersect(node.getRect());
    }
}
