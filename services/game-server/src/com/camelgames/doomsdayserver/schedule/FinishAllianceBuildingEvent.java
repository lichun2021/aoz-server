package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.tools.Time;

public class FinishAllianceBuildingEvent extends ScheduleEvent {
    long buildingId;
    int finishTime;
    long allianceId;

    @Override
    public void exec() {
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceId, buildingId);
        if (building != null) {
            AllianceBuildingService.instance.finishBuilding(building);
        }
    }

    public FinishAllianceBuildingEvent(long allianceId, long buildingId, int finishTime) {
        super(finishTime * Time.Second - Time.nowLong());
        this.buildingId = buildingId;
        this.finishTime = finishTime;
        this.allianceId = allianceId;
    }

    @Override
    public void onFailed(Throwable e) {

    }
}
