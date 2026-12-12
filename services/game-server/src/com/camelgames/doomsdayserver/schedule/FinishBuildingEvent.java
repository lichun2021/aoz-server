package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class FinishBuildingEvent extends ScheduleEvent {
    long uid;
    long bid;
    int finishTime;
    BuildingStatus status;

    @Override
    public void exec() {
        try {
            UserInfo uInfo = AccountService.instance.getUserInfo(uid);
            if (uInfo == null) {
                LoggerService.debug("user %d is leaving server %d", uid, ConstantConfig.server_id);
                return;
            }
            if (uInfo.isLocalUser() || uInfo.isJumpedCrossWar()) {
                Building building = CityService.instance.getBuildingById(uInfo, bid);
                if (building != null && finishTime == building.getFinishTime() && building.getStatus() == status) {
                    switch (status) {
                    case upgrading:
                    case construct:
                        CityService.instance.finishBuildingConstuct(uid, bid);
                        break;
                    case producing:
                        CityService.instance.finishBuildingProduce(uid, bid);
                        break;
                    case demolishing:
                        CityService.instance.finishBuildingDemolish(uid, bid);
                        break;
                    }
                    CityService.instance.addBuildTimeLeftLog(building, "finish_" + status.name());
                }
            }
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error! user_id=" + uid + "  building_id=" + bid, e);
        }
    }

    public FinishBuildingEvent(long uid, long bid, int finishTime, BuildingStatus status) {
        super((finishTime - Time.nowInt()) * Time.Second);
        this.uid = uid;
        this.bid = bid;
        this.finishTime = finishTime;
        this.status = status;
    }

    @Override
    public String getId() {
        return getId(uid, bid);
    }

    public static String getId(long userId, long buildingId) {
        return FinishBuildingEvent.class.getSimpleName() + userId + "_" + buildingId;
    }
}
