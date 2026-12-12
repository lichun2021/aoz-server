package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import com.camelgames.doomsdayserver.configs.FighterSkillConf;
import com.camelgames.doomsdayserver.configs.FighterSkillConf.FighterSkillLevelConf;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class WarPlaneTechConfigs {
    public static strictfp class WarPlaneTechLevelConfig {
        public int type;
        public int gid;
        public int level;
        public int fightPowerInt;
        public List<Double> castData;
        public List<Integer> effects;

        public WarPlaneTechLevelConfig(int type, int gid) {
            this.gid = gid;
            this.type = type;
        }

        public void FromMp(FighterSkillLevelConf mp) {
            this.level = mp.getLevel();
            this.fightPowerInt = mp.getFightPower();
            this.castData = mp.getCastData();
            this.effects = mp.getAttributeEffect();
//                    --for client
//                    --self.costItem = ConvertToRewardList(mp.co)
//                    --self.effectShow = mp.at_e_s or mp.at_e
//                    --for client end
        }
    }

    public static strictfp class WarPlaneTechConfig {
        public int gid;
        public TreeMap<Integer, WarPlaneTechLevelConfig> configs;
        public int maxLevel;
        public List<Integer> sortedLevels;
        public WarPlaneTechConfig(int gid) {
            this.gid = gid;
            this.configs = new TreeMap<>();
            this.maxLevel = -100;
            this.sortedLevels = new ArrayList<>();
        }

        public void AddConfig(WarPlaneTechLevelConfig config) {
            int level = config.level;
            this.configs.put(level, config);
            this.sortedLevels.add(level);
            if (this.maxLevel < level) {
                this.maxLevel = level;
            }
        }

        public WarPlaneTechLevelConfig GetConfigByLevel(int level) {
            return this.configs.get(level);
        }

        public Integer GetNextLevel(int level) {
            for (int lvl : this.sortedLevels) {
                if (level < lvl) {
                    return lvl;
                }
            }
            return null;
        }


        public WarPlaneTechLevelConfig GetNextLevelConfig(int level) {
            return this.GetConfigByLevel(this.GetNextLevel(level));
        }
    }

    public Map<Integer, WarPlaneTechConfig> configs;

    public void FromMp(Map<Integer, FighterSkillConf> mp) {
        this.configs = new HashMap<>();
        for (Entry<Integer, FighterSkillConf> entry : mp.entrySet()) {
            int gid = entry.getKey();
            FighterSkillConf data = entry.getValue();
            WarPlaneTechConfig techConfig = this.configs.get(gid);
            if (techConfig == null) {
                techConfig = new WarPlaneTechConfig(gid);
                this.configs.put(gid, techConfig);
            }
//            --[[        --for client
//            local skillType = GetTitanSKillGidType(gid)
//            local category = self.categories[skillType]
//            if category and not category.configs[gid] then
//            category.configs[gid] = techConfig
//            end
//                    --for client end]]
            for (FighterSkillLevelConf level : data.getFighterSkillLevelConfs()) {
                WarPlaneTechLevelConfig techLevel = new WarPlaneTechLevelConfig(data.getType(), data.getGid());
                techLevel.FromMp(level);
                techConfig.AddConfig(techLevel);
            }
        }
        for (WarPlaneTechConfig techConfig : this.configs.values()) {
            techConfig.sortedLevels.sort(new Comparator<Integer>() {
                @Override
                public int compare(Integer o1, Integer o2) {
                    return o1.compareTo(o2);
                }
            });
        }
    }

    public WarPlaneTechConfig GetConfigByGid(int gid) {
        if (this.configs != null) {
            return this.configs.get(gid);
        }
        return null;
    }

    public WarPlaneTechLevelConfig GetConfigByGidAndLevel(int gid, int level) {
        if (this.configs != null) {
            WarPlaneTechConfig tech = this.configs.get(gid);
            return tech != null ? tech.GetConfigByLevel(level) : null;
        }
        return null;
    }

    public Integer GetMaxLevel(int gid) {
        if (this.configs != null) {
            WarPlaneTechConfig tech = this.configs.get(gid);
            return tech != null ? tech.maxLevel : null;
        }
        return null;
    }

}
