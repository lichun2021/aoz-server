package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class AllianceCityNode extends AllianceMapNode {

    public AllianceCityNode(long nodeId, long allianceId, long buildingId) {
        super(nodeId, allianceId, buildingId, GlobalType.mapAllianceCity.getId());
    }

    @Override
    protected WorldEntity copyTo() {
        AllianceCityNode obj = new AllianceCityNode(id, allianceId, buildingId);
        obj.copyFrom(this);
        return obj;
    }
}
