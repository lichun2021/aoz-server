package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.tools.Time;

public class FinishAllianceBuildingBurnEvent extends ScheduleEvent {
    long allianceId;
    long buildingId;
    int finishTime;

    @Override
    public void exec() {
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceId, buildingId);
        if (building == null) {
            //如果联盟建筑被烧毁了会导致这种情况，暂时只需要记录debug日志，不需要Error级别
            LoggerService.debug("FinishAllianceBuildingBurnEvent allianceId {}, buildingId {} is null ", allianceId, buildingId);
            return;
        }

        if (AllianceBossService.instance.allianceBossCanView(building.getAllianceId()) && building.getGid() == GlobalType.mapAllianceFlag.id()) {
            return;
        }

        if (building.isBurning() && finishTime == building.getFinishBurnTime()) {
            if (building.getHp() == 0) {
                AllianceBuildingService.instance.destory(building, true);
                AllianceBuildingService.instance.addAllianceFlagLog(building, 0, "burn");
            } else {
                AllianceBuildingService.instance.finishBurning(building);
            }
        }
    }

    public FinishAllianceBuildingBurnEvent(long allianceId, long buildingId, int finishTime) {
        super(finishTime * Time.Second - Time.nowLong());
        this.allianceId = allianceId;
        this.buildingId = buildingId;
        this.finishTime = finishTime;
    }

    @Override
    public void onFailed(Throwable e) {

    }
}
