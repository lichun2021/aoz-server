package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;

public class OpenPowerImproveSettlePersonalRewardEvent extends ScheduleEvent {

    OpenPowerImproveConf conf;
    long activityId;
    Map<Long, List<Reward>> rewards;
    boolean firstRecursion;
    
    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }
    
    public OpenPowerImproveSettlePersonalRewardEvent(OpenPowerImproveConf conf, Map<Long, List<Reward>> rewards, long delay, boolean firstRecursion) {
        super(delay);
        this.conf = conf;
        this.activityId = conf.getBase().getId();
        this.rewards = rewards;
        this.firstRecursion = firstRecursion;
    }
    
    @Override
    public void exec() {
        if (firstRecursion || rewards == null) {
            rewards = OpenPowerImproveActivityService.instance.getUnreceivePersonalReward(activityId);
        }
        int send = 0;
        List<Long> copyUserIds = new ArrayList<>(rewards.keySet());
        List<Long> sendUserIds = new ArrayList<>();
        while (copyUserIds.size() > 0) {
            long userId = copyUserIds.remove(0);
            List<Reward> reward = rewards.remove(userId);
            OpenPowerImproveActivityService.instance.sendPersonalRewardMail(userId, conf, reward);
            sendUserIds.add(userId);
            send++;    
        }
        LoggerService.debug("OpenPowerImproveSettlePersonalRewardEvent send personal reward mail send {} userIds {}",
                send, sendUserIds);
        if (rewards.size() > 0) {
            ScheduleEventManager.instance
                    .submit(new OpenPowerImproveSettlePersonalRewardEvent(conf, rewards, 0, false));
        } else {
            OpenPowerImproveActivityService.instance.setPersonalRewardSent(activityId);
        } 
    }

}
