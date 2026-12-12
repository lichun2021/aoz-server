package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;

public class FinishNewLotteryBoxRewardEvent extends ScheduleEvent {
    NewLotteryActivityConf conf;
    long rewardTime;
    Map<Long, List<Integer>> boxRecord;
    
    public FinishNewLotteryBoxRewardEvent(NewLotteryActivityConf conf, long rewardTime, Map<Long, List<Integer>> boxRecord) {
        super(0);
        this.conf = conf;
        this.rewardTime = rewardTime;
        this.boxRecord = boxRecord;
    }
    
    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), conf.getBase().getId()); // 要能唯一确定一个event
    }
    
    @Override
    public void exec() {
        if (!boxRecord.isEmpty()) {
            Entry<Long, List<Integer>> entry = boxRecord.entrySet().iterator().next();
            long userId = entry.getKey();
            List<Integer> boxes = entry.getValue();
            LoggerService.debug("FinishNewLotteryBoxRewardEvent acitvityId="+conf.getBase().getId()+" userId="+userId);
            NewLotteryActivityManager.instance.giveBoxReward(userId, conf, rewardTime, boxes);
            boxRecord.remove(userId);
        }
        if (!boxRecord.isEmpty()) {
            ScheduleEventManager.instance.submit(new FinishNewLotteryBoxRewardEvent(conf, rewardTime, boxRecord));
        }
        else {
            NewLotteryActivityManager.instance.setBoxRewardStateSent(conf.getBase().getId());
        }
    }

}
