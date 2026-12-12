package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.tools.Time;

public class CheckOpenPowerImproveActivityEvent extends ScheduleEvent {

    long activityId;
    
    public CheckOpenPowerImproveActivityEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }
    
    
    @Override
    public void exec() {
        OpenPowerImproveActivityManager manager = OpenPowerImproveActivityManager.instance;
        OpenPowerImproveConf conf = manager.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.error("OpenPowerImproveConf is null, activityId {}", activityId);
            return;
        }
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(activityId);
        if (info == null) {
            LoggerService.error("CheckOpenPowerImproveActivityEvent UserPowerImproveActInfo == null, activityId {}", activityId);
            return;
        }
        int now = Time.nowInt();
        int endTime = info.getEndTime();
        long finishDelay = Math.max(0, endTime - now) * Time.Second;
        
        // finish 发奖
        if (!info.isPersonalRewarded()) {
            ScheduleEventManager.instance.submit(new OpenPowerImproveSettlePersonalRewardEvent(conf, null, finishDelay + Time.Minute, true));
        }
        if (!info.isRankRewarded()) {
            ScheduleEventManager.instance.submit(new OpenPowerImproveSettleRankRewardEvent(conf, null, finishDelay + Time.Minute * 2, true));
        }
    }

}
