package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import com.camelgames.doomsdayserver.configs.RoyalWarItemConf;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public strictfp class SurvivalConfigs {

    public strictfp static class SurvivalConfig {
        public int gid;
        public int level;
        public int type;
        public boolean isGold;
        public int duration;
        public int price;
        public int quality;
        public int sort;
        public boolean isSold;
        public List<Integer> effects;
        public List<Integer> effects1;
        public List<Integer> goldList;
        public int useLimit;


        public SurvivalConfig(RoyalWarItemConf mp) {
            this.gid = mp.getGid();
            this.level = 0;
            this.type = mp.getType();
            this.isGold = mp.isCanGoldBuy();
            this.duration = mp.getMinutes();
            this.price = mp.getPrice();
            this.quality = mp.getQuality();
            this.sort = mp.getSort();
            this.isSold = mp.isCanBuy();
            this.effects = mp.getEffect();
            this.effects1 = mp.getEffect1();
            this.goldList = mp.getGold();
            this.useLimit = mp.getUseLimit();
        }
    }

    public Map<Integer, SurvivalConfig> itemConfigMap;

    public SurvivalConfigs() {
        this.itemConfigMap = new HashMap<>();
    }

    public void FromMp(List<RoyalWarItemConf> mp) {
        if (mp == null) {
            return;
        }
        for (RoyalWarItemConf data : mp) {
            SurvivalConfig config = new SurvivalConfig(data);
            this.itemConfigMap.put(config.gid, config);
        }
    }

    public SurvivalConfig GetItemConfig(int gid) {
        return this.itemConfigMap.get(gid);
    }

    // ---@return DG_ItemConfig[]
    public List<SurvivalConfig> GetSortItemConfigList() {
        List<SurvivalConfig> list = new ArrayList<>();
        for (SurvivalConfig v : this.itemConfigMap.values()) {
            list.add(v);
        }
        list.sort(new Comparator<SurvivalConfig>() {
            @Override
            public int compare(SurvivalConfig o1, SurvivalConfig o2) {
                if (o1.sort == o2.sort) {
                    return 0;
                }
                return o1.sort < o2.sort ? -1 : 1;
            }
        });
        return list;
    }
}
