package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;

public class AllianceBountySettleStarRankRewardEvent extends ScheduleEvent {

    AllianceBountyActivityConf conf;
    long activityId;
    Map<Long, Map<Integer, List<Reward>>> rewards;
    boolean firstRecursion;
    
    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }
    
    public AllianceBountySettleStarRankRewardEvent(AllianceBountyActivityConf conf, Map<Long, Map<Integer, List<Reward>>> rewards, long delay, boolean firstRecursion) {
        super(delay);
        this.conf = conf;
        this.activityId = conf.getBase().getId();
        this.rewards = rewards;
        this.firstRecursion = firstRecursion;
    }
     
    @Override
    public void exec() {
        if (firstRecursion || rewards == null) {
            AllianceBountyActivityService.instance.loadCrossRank(activityId);
            AllianceBountyActivityService.instance.createTop10BroadcastMail(conf);
            rewards = AllianceBountyActivityService.instance.getStarRankUserReward(activityId);
        }
        int send = 0;
        List<Long> copyUserIds = new ArrayList<>(rewards.keySet());
        List<Long> sendUserIds = new ArrayList<>();
        while (copyUserIds.size() > 0) {
            long userId = copyUserIds.remove(0);
            Map<Integer, List<Reward>> rankReward = rewards.remove(userId);
            for (Entry<Integer, List<Reward>> record : rankReward.entrySet()) {
                int rank = record.getKey();
                List<Reward> reward = record.getValue();
                AllianceBountyActivityManager.instance.sendStarRankRewardMail(userId, conf, rank, reward);
                sendUserIds.add(userId);
                send++;
            }
        }
        LoggerService.debug("AllianceBountySettleStarRankRewardEvent send star rank reward mail send {} userIds {}",
                send, sendUserIds);
        if (rewards.size() > 0) {
            ScheduleEventManager.instance
                    .submit(new AllianceBountySettleStarRankRewardEvent(conf, rewards, 0, false));
        } else {
            AllianceBountyActivityManager.instance.setStarRankRewardSent(activityId);
        }
    }

}
