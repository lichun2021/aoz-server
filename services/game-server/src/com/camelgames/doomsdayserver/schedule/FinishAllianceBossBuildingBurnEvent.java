package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.tools.Time;

public class FinishAllianceBossBuildingBurnEvent extends ScheduleEvent {
    long buildingId;
    int finishTime;
    private long globalStateId;
    long allianceId;

    @Override
    public String getId() {
        return getAllianceBossBurnEventId(buildingId);
    }

    public static String getAllianceBossBurnEventId(long id) {
        return FinishAllianceBossBuildingBurnEvent.class.getSimpleName() + id;
    }

    @Override
    public void exec() {
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceId, buildingId);
        if (building != null && building.isBurning() && finishTime >= building.getFinishBurnTime()) {
            if (globalStateId > 0) {
                AllianceBossState state = AllianceBossService.instance.closeAllianceBossByAllianceId(building.getAllianceId(), globalStateId);
                if (state != null && !state.isClosed()) {
                    // 正处于战斗中延迟30秒执行
                    ScheduleEventManager.instance.submit(new AllianceBossWarFinishEvent(30 * 1000L, allianceId, globalStateId));
                }
            }
        }
    }

    public FinishAllianceBossBuildingBurnEvent(long allianceId, long buildingId, int finishTime, long globalStateId) {
        super(finishTime * Time.Second - Time.nowLong());
        this.buildingId = buildingId;
        this.finishTime = finishTime;
        this.globalStateId = globalStateId;
        this.allianceId = allianceId;
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new AllianceBossWarFinishEvent(30 * 1000L, allianceId, globalStateId));
    }

}
