package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.tools.RandomElementFactory;

public class WorshipConfManager {

    private static WorshipConfManager instance;

    public static WorshipConfManager getInstance() {
        if (instance == null) {
            instance = new WorshipConfManager();
        }
        return instance;
    }

    private WorshipConfManager() {
        instance = this;
    }

    public List<Reward> randomWorshipRewards() {
        RandomElementFactory<WorshipUserConf> factory = new RandomElementFactory<WorshipUserConf>();
        for (WorshipUserConf conf : ConfigManager.getInstance().getWorshipUserConfMap().values()) {
            factory.add(conf, 100);
        }
        return factory.get().getRewards();
    }

}
