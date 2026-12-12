package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;

public class STWarRewardConfManager {

    public static List<Reward> getUserReward(int sortIdx) {
        for (STWarRewardConf conf : ConfigManager.getInstance().getStWarUserReward()) {
            if (conf.getMin() <= sortIdx && sortIdx <= conf.getMax()) {
                return conf.getReward();
            }
        }
        return new ArrayList<Reward>();
    }

    public static List<Reward> getAlliReward(int sortIdx) {
        for (STWarRewardConf conf : ConfigManager.getInstance().getStWarAlliReward()) {
            if (conf.getMin() <= sortIdx && sortIdx <= conf.getMax()) {
                return conf.getReward();
            }
        }
        return new ArrayList<Reward>();
    }

}
