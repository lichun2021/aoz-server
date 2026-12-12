package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public strictfp class OccupiedWarConfigs {
    public static strictfp class OWItemConfig {
        public int addPoints;
        public List<Integer> effects;
        public List<Integer> effects1;
        public int gid;
        public boolean isGold;
        public List<Integer> goldList;
        public int duration;
        public List<Integer> price;
        public int quality;
        public int sort;
        public boolean isSold;
        public int type;
        public int useLimit;
        public int buffMaxCount;

        public OWItemConfig(SurvivalWarItemConf mp) {
            this.addPoints = mp.getAddPoints();
            this.effects = mp.getEffect();
            this.effects1 = mp.getEffect1();
            this.gid = mp.getGid();
            this.isGold = mp.isCanGoldBuy();
            this.goldList = mp.getGold();
            this.duration = mp.getMinutes();
            this.price = mp.getPrice();
            this.quality = mp.getQuality();
            this.sort = mp.getSort();
            this.isSold = mp.isCanBuy();
            this.type = mp.getType();
            this.useLimit = mp.getUseLimit();
            this.buffMaxCount = this.effects != null && this.effects.size() > 1 ? this.effects.get(1) : 0;
        }
    }

    public static strictfp class OWItemConfigs {
        public Map<Integer, OWItemConfig> itemConfigMap;

        public OWItemConfigs() {
            this.itemConfigMap = new HashMap<>();
        }

        public void FromMp(List<SurvivalWarItemConf> mp) {
            if (mp == null) {
                return;
            }
            for (SurvivalWarItemConf data : mp) {
                OWItemConfig config = new OWItemConfig(data);
                this.itemConfigMap.put(config.gid, config);
            }
        }

        public OWItemConfig GetItemConfig(int gid) {
            return this.itemConfigMap.get(gid);
        }
    }
}
