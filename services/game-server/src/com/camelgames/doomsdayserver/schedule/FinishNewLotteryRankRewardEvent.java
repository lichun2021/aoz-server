package com.camelgames.doomsdayserver.schedule;

import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.NewLotteryRankType;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;

public class FinishNewLotteryRankRewardEvent extends ScheduleEvent {
    NewLotteryActivityConf conf;
    long rewardTime;
    int category;
    Map<Long, Integer> record;
    
    public FinishNewLotteryRankRewardEvent(NewLotteryActivityConf conf, long rewardTime, int category, Map<Long, Integer> record) {
        super(0);
        this.conf = conf;
        this.rewardTime = rewardTime;
        this.category = category;
        this.record = record;
    }
    
    @Override
    public String getId() {
        return String.format("%s_%d_%d", this.getClass().getName(), conf.getBase().getId(), category); // 要能唯一确定一个event
    }
    
    @Override
    public void exec() {
        if (!record.isEmpty()) {
            Entry<Long, Integer> entry = record.entrySet().iterator().next();
            long userId = entry.getKey();
            int rank = entry.getValue();
            LoggerService.debug("FinishNewLotteryRankRewardEvent acitvityId="+conf.getBase().getId()+" userId="+userId);
            NewLotteryActivityManager.instance.giveRankReward(userId, conf, rewardTime, category, rank);
            record.remove(userId);
        }
        if (!record.isEmpty()) {
            ScheduleEventManager.instance.submit(new FinishNewLotteryRankRewardEvent(conf, rewardTime, category, record));
        }
        else {
            if (category == NewLotteryRankType.local.id()) {
                NewLotteryActivityManager.instance.setLocalRankRewardStateSent(conf.getBase().getId());
            }
            else if (category == NewLotteryRankType.cross.id()) {
                NewLotteryActivityManager.instance.setCrossRankRewardStateSent(conf.getBase().getId());
            }
        }
    }

}
