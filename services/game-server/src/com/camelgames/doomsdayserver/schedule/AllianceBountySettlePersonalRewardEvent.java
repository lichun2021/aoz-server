package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;

public class AllianceBountySettlePersonalRewardEvent extends ScheduleEvent {
    AllianceBountyActivityConf conf;
    long activityId;
    Map<Long, List<Reward>> rewards;
    boolean firstRecursion;

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    public AllianceBountySettlePersonalRewardEvent(AllianceBountyActivityConf conf, Map<Long, List<Reward>> rewards, long delay,
            boolean firstRecursion) {
        super(delay);
        this.conf = conf;
        this.activityId = conf.getBase().getId();
        this.rewards = rewards;
        this.firstRecursion = firstRecursion;
    }

    @Override
    public void exec() {
        if (firstRecursion || rewards == null) {
            rewards = AllianceBountyActivityService.instance.getUnreceivePersonalReward(activityId);
        }
        int send = 0;
        List<Long> copyUserIds = new ArrayList<>(rewards.keySet());
        List<Long> sendUserIds = new ArrayList<>();
        while (copyUserIds.size() > 0) {
            long userId = copyUserIds.remove(0);
            List<Reward> reward = rewards.remove(userId);
            AllianceBountyActivityManager.instance.sendPersonalRewardMail(userId, conf, reward);
            AllianceBountyActivityManager.instance.setUserPersonalRewardSent(userId, activityId);
            sendUserIds.add(userId);
            send++;    
        }
        LoggerService.debug("AllianceBountySettlePersonalRewardEvent send personal reward mail send {} userIds {}",
                send, sendUserIds);
        if (rewards.size() > 0) {
            ScheduleEventManager.instance
                    .submit(new AllianceBountySettlePersonalRewardEvent(conf, rewards, 0, false));
        } else {
            AllianceBountyActivityManager.instance.setPersonalRewardSent(activityId);
        }
    }

}
