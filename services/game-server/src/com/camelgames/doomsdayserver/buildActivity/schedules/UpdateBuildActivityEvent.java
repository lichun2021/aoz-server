package com.camelgames.doomsdayserver.buildActivity.schedules;

import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDbToolManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActServer;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.BuildActivityManager;
import com.camelgames.tools.Time;

import java.util.List;

public class UpdateBuildActivityEvent extends ScheduleEvent {
    @Override
    public void exec() {
        List<BuildActServer> actSvrList = BuildActivityDbToolManager.instance.getReadDbTool().queryList(
                "select * from " + BuildActServer.EntryTableName + " where server_id = ?",
                BuildActServer.class, new Object[] {ConstantConfig.server_id });
        for (BuildActServer actSvr : actSvrList) {
            BuildActivityConf conf = BuildActivityManager.instance.getActivityConf(actSvr.getActivityId());
            if (conf == null) {
                LoggerService.debug("UpdateBuildActivityEvent conf {} is null", actSvr.getActivityId());
                continue;
            }
            BuildAct act = BuildActivityDataManager.instance.getActById(conf.getBase().getId());
            if (act == null) {
                LoggerService.debug("UpdateBuildActivityEvent act {} is null", actSvr.getActivityId());
                continue;
            }
//            if (!actSvr.isPersonalRankReward() && Time.nowLong() >= act.getEndTime() + (5 + (int) (Math.random() * 5)) * Time.Minute) {
//                BuildActivityService.instance.sendPersonalRankMail(conf);
//                actSvr.setPersonalRankReward(true);
//                BuildActivityDbToolManager.instance.update(actSvr);
//            } else
            if (!actSvr.isTaskReward() && Time.nowLong() >= act.getEndTime() + (5 + (int) (Math.random() * 5)) * Time.Minute) {
                BuildActivityService.instance.sendUnrecieveTaskRewardMail(conf);
                actSvr.setTaskReward(true);
                BuildActivityDbToolManager.instance.update(actSvr);
            }
        }
    }
}
