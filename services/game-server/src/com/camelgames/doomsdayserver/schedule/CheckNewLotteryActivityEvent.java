package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.ActivityNewLotteryState;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.NewLotteryActivityService;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;

public class CheckNewLotteryActivityEvent extends ScheduleEvent {
    long activityId;
    int groupId;
    
    public CheckNewLotteryActivityEvent(long activityId, int groupId, long delay) {
        super(delay);
        this.activityId = activityId;
        this.groupId = groupId;
    }
    
    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }
    
    @Override
    public void exec() {
        NewLotteryActivityConf conf = NewLotteryActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.error("NewLotteryActivityConf is null, activityId=%d", activityId);
            return;
        }
        LoggerService.debug("CheckNewLotteryActivityEvent activityId="+activityId+" start");
        ActivityNewLotteryState stateEntry = NewLotteryActivityService.instance.findOrCreateNewLotteryState(activityId);

        if (!stateEntry.getBoxRewardSent()) {
            NewLotteryActivityService.instance.addBoxRewardEvent(conf);
        }
        if (!stateEntry.getLocalRankSent()) {
            NewLotteryActivityService.instance.addLocalRankRewardEvent(conf);
        }
        if (!stateEntry.getCrossRankSent()) { // 包含了向近期活跃用户发送前10名玩家的公告邮件
            NewLotteryActivityService.instance.addCrossRankRewardEvent(conf);
        }
    }

}
