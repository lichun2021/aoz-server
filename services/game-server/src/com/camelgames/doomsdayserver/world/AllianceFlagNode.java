package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.tools.Time;

public class AllianceFlagNode extends AllianceMapNode {
    public AllianceFlagNode(long nodeId, long allianceId, long buildingId) {
        super(nodeId, allianceId, buildingId, GlobalType.mapAllianceFlag.getId());
    }

    @Override
    protected WorldEntity copyTo() {
        AllianceFlagNode obj = new AllianceFlagNode(id, allianceId, buildingId);
        obj.copyFrom(this);
        return obj;
    }

    // 当有驻防部队进入,刷新hp,清空buringTime和startBurnTime
    public void refreshFlagHp() {
        int currentHp = getCurrentHp();
        finishBurnTime = 0;
        startBurnTime = 0;
        hp = currentHp;
        burning = false;
    }

    // 怪物攻击,设置燃烧状态
    public void startBuring(int burnSpeed) {
        startBurnTime = Time.nowInt();
        finishBurnTime = (int) (startBurnTime + hp * 3600.0f / burnSpeed);
        burning = true;
    }

}
