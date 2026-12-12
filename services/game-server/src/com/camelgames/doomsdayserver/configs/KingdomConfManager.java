package com.camelgames.doomsdayserver.configs;

import java.util.Map;

import com.google.common.collect.Maps;

public class KingdomConfManager {

    private static KingdomConfManager instance;

    public static KingdomConfManager getInstance() {
        if (instance == null) {
            instance = new KingdomConfManager();
        }
        return instance;
    }

    private KingdomConfManager() {
        instance = this;
    }

    public Map<Integer, Integer> getKingPackage() {
        Map<Integer, Integer> map = Maps.newHashMap();
        for (KingdomPackageConf conf : ConfigManager.getInstance().getKingdomPackageConfMap().values()) {
            map.put(conf.getGid(), conf.getCount());
        }
        return map;
    }

}
