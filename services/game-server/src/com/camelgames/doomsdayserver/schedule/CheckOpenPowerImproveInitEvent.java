package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.tools.Time;

public class CheckOpenPowerImproveInitEvent extends ScheduleEvent {

    long activityId;
    
    public CheckOpenPowerImproveInitEvent(long activityId) {
        super(Time.Minute);
        this.activityId = activityId;
    }
    
    @Override
    public void exec() {
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.debug("CheckOpenPowerImproveInitEvent conf is null {}", activityId);
            return;
        }
        int serverLoopOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
        if (serverLoopOpenTime <= 0) {
            // 还未开服,1分钟后再检查
            LoggerService.debug("CheckOpenPowerImproveInitEvent server not open");
            ScheduleEventManager.instance.submit(new CheckOpenPowerImproveInitEvent(activityId));
            return;
        }   
        int now = Time.nowInt();
        int startTime = conf.getBase().getBeginTime();
        int endTime = conf.getBase().getEndTime();
        int endViewTime = conf.getEndViewTime();
        if (now > endViewTime) {
            LoggerService.debug("CheckOpenPowerImproveInitEvent activity {} now {} > end view time {}", activityId, now, endViewTime);
            return;
        }
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(conf.getBase().getId());
        if (info == null) {
            info = new UserPowerImproveActInfo();
            info.setActivityId(conf.getBase().getId());
            info.setType(conf.getTaskType());
            info.setStartTime(startTime); 
            info.setEndTime(endTime);
            info.setEndViewTime(endViewTime);
            OpenPowerImproveActivityService.instance.create(info);
            long delay = Math.max(0, startTime - Time.nowLong());
            ScheduleEventManager.instance.submit(new CheckOpenPowerImproveActivityEvent(conf.getBase().getId(), delay));
            if (OpenPowerImproveActivityManager.instance.getRanking(conf.getBase().getId()) == null) {
                OpenPowerImproveActivityManager.instance.initRanking(conf.getBase().getId());
            }
            LoggerService.debug("CheckOpenPowerImproveInitEvent activity {} initRanking", activityId);
        }
    }

}
