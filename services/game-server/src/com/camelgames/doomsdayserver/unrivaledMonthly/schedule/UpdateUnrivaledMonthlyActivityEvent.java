package com.camelgames.doomsdayserver.unrivaledMonthly.schedule;

import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.unrivaledMonthly.UnrivaledMonthlyDBToolManager;
import com.camelgames.doomsdayserver.unrivaledMonthly.UnrivaledMonthlyService;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyActivity;
import com.camelgames.tools.Time;

import java.util.List;

public class UpdateUnrivaledMonthlyActivityEvent extends ScheduleEvent {

    public UpdateUnrivaledMonthlyActivityEvent() {
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void exec() {
        List<UnrivaledMonthlyActivity> actSvrList = UnrivaledMonthlyDBToolManager.instance.getReadDbTool().queryList(
                "select * from " + UnrivaledMonthlyActivity.EntryTableName + " where server_id = ?",
                UnrivaledMonthlyActivity.class, new Object[] {ConstantConfig.server_id });
        for (UnrivaledMonthlyActivity actSvr : actSvrList) {
            UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getActById(actSvr.getActivityId());
            if (conf == null) {
                LoggerService.debug("UpdateUnrivaledMonthlyActivityEvent conf {} is null", actSvr.getActivityId());
                continue;
            }
            if (!actSvr.isRankReward() && Time.nowInt() > (conf.getBase().getEndTime() + 30)) {
                UnrivaledMonthlyService.instance.sendMail(conf);
                actSvr.setRankReward(true);
                UnrivaledMonthlyDBToolManager.instance.updateUnrivaledMonthlyActivity(actSvr);
                LoggerService.debug("UpdateUnrivaledMonthlyActivityEvent success. activityId: {}", actSvr.getActivityId());
            }
        }
    }
}
