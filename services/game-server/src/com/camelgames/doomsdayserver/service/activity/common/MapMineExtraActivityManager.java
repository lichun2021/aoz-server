package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MapMineExtraActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;

public class MapMineExtraActivityManager extends CommonActivityManager {
    public static MapMineExtraActivityManager instance;

    public MapMineExtraActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.mapMineExtra;
    }


    public List<Reward> getReward(int resourceGid, int count, int startTime, int endTime) {
        List<Reward> rewards = new ArrayList<Reward>();
        try {
            for (CommonActivityConf commConf : activityList) {
                MapMineExtraActivityConf conf = (MapMineExtraActivityConf) commConf;
                if (!conf.isFinished() && (conf.timeIsInActivity(startTime) || conf.timeIsInActivity(Time.nowInt()))) {
                    rewards.addAll(conf.getRewards(resourceGid, count));
                }
            }
        } catch (Exception e) {
            LoggerService.error("MapMineExtraActivityManager。getReward error. resourceGid:" + resourceGid + " count:" + count + " startTime:" + startTime + " endTime:" + endTime, e);
        }
        rewards = RewardUtil.combine(rewards);
        LoggerService.debug("MapMineExtraActivityManager。getReward finished. resourceGid:" + resourceGid + " count:" + count + " startTime:" + startTime + " endTime:" + endTime + "rewards:"
                + (rewards.size() > 0 ? rewards.get(0).getId() + ":" + rewards.get(0).getCount() : 0));
        return rewards;

    }
}