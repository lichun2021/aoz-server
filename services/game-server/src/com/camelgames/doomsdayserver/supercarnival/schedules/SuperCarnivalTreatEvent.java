package com.camelgames.doomsdayserver.supercarnival.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

public class SuperCarnivalTreatEvent extends ScheduleEvent {

    private long userId;
    private long warId;

    public SuperCarnivalTreatEvent(long userId, long warId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.userId = userId;
        this.warId = warId;
    }

    @Override
    public void exec() {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || !war.isFight()) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null) {
            return;
        }
        if (user.isLocalUser()) {
            if (user.isJumpedCrossWar()) {
                return;
            } else {
                MapNodeManager.getInstance().lockNode(user.getCityNodeId());
            }
        } else {
            if (user.isJumpedToServer(ConstantConfig.server_id)) {
                MapNodeManager.getInstance().lockNode(user.getJumpedCityNodeId());
            } else {
                return;
            }
        }
        List<SuperCarnivalWarHospital> hospitals = SuperCarnivalHospitalService.instance.findHospitalList(userId);
        for (SuperCarnivalWarHospital hospital : hospitals) {
            if (war.getId() == hospital.getWarId()) {
                SuperCarnivalHospitalService.instance.updateHospital(hospital);
            }
        }
//        SuperCarnivalHospitalService.instance.harvestHospital(user, "super-carnival-harvest-event");  //  mantis 0090262: 跨服大循环：跨服激战医院治疗完毕可收取士兵的时候，激战图标没有红点，得重新登录才会出现
    }

    @Override
    public String getId() {
        return getEventId(userId, warId);
    }

    public static String getEventId(long userId, long warId) {
        return SuperCarnivalTreatEvent.class.getSimpleName() + "_user_" + userId + "_war_" + warId;
    }

    public static void submitEvent(long userId) {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || !war.isFight()) {
            return;
        }
        List<SuperCarnivalWarHospital> hospitals = SuperCarnivalHospitalService.instance.findHospitalList(userId);
        for (SuperCarnivalWarHospital hospital : hospitals) {
            if (hospital.getTreatTime() == 0 || hospital.getTreatTime() <= Time.nowLong()) {
                continue;
            }
            SuperCarnivalTreatEvent ent = new SuperCarnivalTreatEvent(userId, hospital.getWarId(), hospital.getTreatTime());
            ScheduleEventManager.instance.submit(ent);
        }
    }

}
