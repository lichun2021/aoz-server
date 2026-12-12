package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NPC4ExtraActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;

public class NPC4ExtraActivityManager  extends CommonActivityManager {
    public static NPC4ExtraActivityManager instance;

    public NPC4ExtraActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.RuinsExtra;
    }


    public List<Reward> getReward(int wave) {
        List<Reward> rewards = new ArrayList<Reward>();
        try {
            for (CommonActivityConf commConf : activityList) {
                NPC4ExtraActivityConf conf = (NPC4ExtraActivityConf) commConf;
                if (conf.timeIsInActivity(Time.nowInt())) {
                    rewards.addAll(conf.getRewards(wave));
                }
            }
        } catch (Exception e) {
            LoggerService.error("NPC4ExtraActivityManager。getReward error. wave:" + wave, e);
        }

        rewards = RewardUtil.combine(rewards);
        LoggerService.debug("NPC4ExtraActivityManager。getReward  wave:" + wave + " reward:" + (rewards.size() > 0 ? rewards.get(0).getId() + ":" + rewards.get(0).getCount() : 0));
        return rewards;
    }

}
