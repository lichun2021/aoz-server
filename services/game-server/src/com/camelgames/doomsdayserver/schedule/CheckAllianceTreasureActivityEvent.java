package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.common.AllianceTreasureActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.tools.Time;

public class CheckAllianceTreasureActivityEvent extends ScheduleEvent {
    long activityId;
    
    public CheckAllianceTreasureActivityEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }
    
    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }
    
    @Override
    public void exec() {
        AllianceTreasureActivityManager manager = AllianceTreasureActivityManager.instance;
        AllianceTreasureActivityConf conf = manager.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.error("AllianceTreasureActivityConf is null, activityId=%d", activityId);
            return;
        }
        long nowLong = Time.nowLong();
        int preview = conf.getBase().getPreviewTime(); // activity表的preview_time是时间差，不是时间戳
        int startTime = conf.getBase().getBeginTime();
        int endTime = conf.getBase().getEndTime();
        
        long previewDelay = (startTime - preview) * Time.Second - nowLong;
        long dayOneDelay = Time.startOfDay(endTime*Time.Second) - Time.Day - nowLong; // 目前活动2天是写死的
        long dayTwoDelay = Time.startOfDay(endTime*Time.Second) - nowLong; // 目前活动2天是写死的
        long finishDelay = endTime*Time.Second - nowLong;
        
        previewDelay = Math.max(0, previewDelay);
        dayOneDelay = Math.max(0, dayOneDelay + 5*Time.Minute);
        dayTwoDelay = Math.max(0, dayTwoDelay + 5*Time.Minute);
        finishDelay = Math.max(0, finishDelay + 5*Time.Minute);
        
        LoggerService.debug("CheckAllianceTreasureActivityEvent activityId="+activityId+", previewDelay="+previewDelay+", dayOneDelay="+dayOneDelay+", dayTwoDelay="+dayTwoDelay+", finishDelay="+finishDelay);
        if (!manager.isPreviewMailSent(activityId) && 
                (previewDelay > 0 || (previewDelay == 0 && nowLong < startTime*Time.Second)) // 还未到预告时间，或正在预告期间，发预告邮件
                ) {
            AllianceTreasureActivityManager.instance.addPreviewMailEvent(activityId, previewDelay);
        }
        if (!manager.isDailyRewardSent(activityId, 1))
            AllianceTreasureActivityManager.instance.addDailyRewardEvent(activityId, dayOneDelay, 1); // 第一天未领的每日任务奖励发放
        if (!manager.isDailyRewardSent(activityId, 2))
            AllianceTreasureActivityManager.instance.addDailyRewardEvent(activityId, dayTwoDelay, 2); // 第二天未领的每日任务奖励发放
        if (!manager.isFinalRewardSent(activityId))
            AllianceTreasureActivityManager.instance.addFinishRewardEvent(activityId, finishDelay);   // 活动期间未领的个人和联盟奖励发放
    }
}
