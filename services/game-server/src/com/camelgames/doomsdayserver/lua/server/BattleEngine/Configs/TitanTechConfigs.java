package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import java.util.*;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.configs.TitanEquipSkillsConf;
import com.camelgames.doomsdayserver.configs.TitanEquipSkillsConf.TitanEquipSkillsLevelConf;
import com.camelgames.doomsdayserver.configs.TitanPassiveSpellConf;
import com.mongodb.util.Hash;

public class TitanTechConfigs {
    
    public static class TitanTechBase {
        public int gid;
        public int level;
        public int fightPowerInt;
        public List<Double> castData;
        public List<Integer> effects;
    }
    
    public static class TitanTechLevelConfig extends TitanTechBase {
        public int type;
        public void FromMp(TitanPassiveSpellConf mp) {
            this.gid = mp.getGid();
            this.level = mp.getLevel();
            this.type = mp.getType();
            this.fightPowerInt = mp.getFightPower();
            {//统一转成double,避免某些奇怪的计算精度问题
                this.castData = new ArrayList<Double>();
                for (float v : mp.getCastData()) {
                    this.castData.add((double) v);
                }
            }
            this.effects = new ArrayList<>(mp.getAttributeEffect());
        }
    }

    public static class TitanTechConfig {
        public int gid;
        public TreeMap<Integer, TitanTechLevelConfig> configs;
        public int maxLevel;
        public List<Integer> sortedLevels;

        public TitanTechConfig(int gid) {
            this.gid = gid;
            this.configs = new TreeMap<>();
            this.maxLevel = -100;
            this.sortedLevels = new ArrayList<>();
        }

        public void AddConfig(TitanTechLevelConfig config) {
            int level = config.level;
            this.configs.put(level, config);
            this.sortedLevels.add(level);

            if (this.maxLevel < level) {
                this.maxLevel = level;
            }
        }

        public TitanTechLevelConfig GetConfigByLevel(int level) {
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

        public TitanTechLevelConfig GetNextLevelConfig(int level) {
            return this.GetConfigByLevel(this.GetNextLevel(level));
        }
    }

    public static class TitanTechConfigCategory {
        public int type;
        public TreeMap<Integer, TitanTechConfig> configs;
        public TitanTechConfigCategory(int titanSkillType) {
            this.type = titanSkillType;
            this.configs = new TreeMap<>();
        }
    }

    public TitanTechConfigCategory allConfigs;
    public void FromMp(Map<Integer, List<TitanPassiveSpellConf>> mp) {
        this.allConfigs = new TitanTechConfigCategory(1);

        for (Entry<Integer, List<TitanPassiveSpellConf>> entry: mp.entrySet()) {
            int gid = entry.getKey();
            List<TitanPassiveSpellConf> levels = entry.getValue();
            TitanTechConfig techConfig = this.allConfigs.configs.get(gid);
            if (techConfig == null) {
                techConfig = new TitanTechConfig(gid);
                this.allConfigs.configs.put(gid,techConfig);
            }

            /* 客户端业务逻辑内容，战斗引擎不需要
            local skillType = GetTitanSKillGidType(gid);
            local category = this.categories[skillType];
            if category and not category.configs[gid] then;
                category.configs[gid] = techConfig;
            end;
            */
            
            for (TitanPassiveSpellConf level:levels) {
                TitanTechLevelConfig techLevel = new TitanTechLevelConfig();
                techLevel.FromMp(level);
                techConfig.AddConfig(techLevel);
            }
        }

        for (TitanTechConfig techConfig : this.allConfigs.configs.values()) {
            Collections.sort(techConfig.sortedLevels);
        }
    }

    public TitanTechConfig GetConfigByGid(int gid) {
        if (this.allConfigs != null) {
            return this.allConfigs.configs.get(gid);
        }
        return null;
    }

    public TitanTechLevelConfig GetConfigByGidAndLevel(int gid, int level) {
        if (this.allConfigs != null) {
            TitanTechConfig tech = this.allConfigs.configs.get(gid);
            if (tech != null) {
                return tech.GetConfigByLevel(level);
            }
        }
        return null;
    }

    public Integer GetMaxLevel(int gid) {
        if (this.allConfigs != null) {
            TitanTechConfig tech = this.allConfigs.configs.get(gid);
            if (tech != null) {
                return tech.maxLevel;
            }
        }
        return null;
    }
    
    public static class TitanEquipSkillLevelConfig extends TitanTechBase {
        public int titanType;
        public int needLevel;
        
        public TitanEquipSkillLevelConfig(TitanEquipSkillsLevelConf mp, int gid) {
            this.gid = gid;
            this.level = mp.getLevel();
            this.titanType = mp.getTitanType();
            this.fightPowerInt = mp.getPower();
            {//统一转成double,避免某些奇怪的计算精度问题
                this.castData = new ArrayList<Double>();
                for (float v : mp.getCastData()) {
                    this.castData.add((double) v);
                }
            }
            this.effects = new ArrayList<>(mp.getAttributeEffect());
            this.needLevel = mp.getNeedLv();
            //--for client
            //--self.costItem = ConvertToRewardList(mp.cost_i)
            //--for client end
        }
    }
    
    public static class TitanEquipSkillConfig {
        public int equipGid;
        public int gid;
        public int titanType;
        public TreeMap<Integer, TitanEquipSkillLevelConfig> configs;
        
        public TitanEquipSkillConfig(TitanEquipSkillsConf mp) {
            this.equipGid = mp.getEquipGid();
            this.gid = mp.getGid();
            this.configs = new TreeMap<>();
            for (TitanEquipSkillsLevelConf v : mp.getLevelConfs()) {
                TitanEquipSkillLevelConfig config = new TitanEquipSkillLevelConfig(v, this.gid);
                this.configs.put(config.level, config);
            }
            this.titanType = this.configs.get(1).titanType;
        }
        
        public TitanEquipSkillLevelConfig GetLevelConfig(int level) {
            return this.configs.get(level);
        }
        
//        function TitanEquipSkillConfig:GetMaxLevel()
//            return table.maxn(self.configs)
//        end 
    }
    
    public static class TitanEquipSkillConfigs {
        public TreeMap<Integer, TitanEquipSkillConfig> equipGidMap;
        public TreeMap<Integer, Integer> skillGidMap;
        public TreeMap<Integer, Map<Integer, TitanEquipSkillConfig>> titanTypeMap;
        
        public void FromMp(List<TitanEquipSkillsConf> mp) {
            equipGidMap = new TreeMap<>();
            skillGidMap = new TreeMap<>();
            titanTypeMap  = new TreeMap<>();
            for (TitanEquipSkillsConf v : mp) {
                TitanEquipSkillConfig config = new TitanEquipSkillConfig(v);
                this.equipGidMap.put(config.equipGid, config);
                this.skillGidMap.put(config.gid, config.equipGid);
                if (this.titanTypeMap.get(config.titanType) == null) {
                    this.titanTypeMap.put(config.titanType, new HashMap<>());
                }
                this.titanTypeMap.get(config.titanType).put(config.equipGid, config);
            }
        }
        
        public TitanEquipSkillConfigs() {
        }

        public TitanEquipSkillConfig GetConfig(int equipGid) {
            return this.equipGidMap.get(equipGid);
        }

        public TitanEquipSkillConfig GetConfigByGid(int gid) {
            return this.equipGidMap.get(this.skillGidMap.get(gid));
        }

        public Map<Integer, TitanEquipSkillConfig> GetConfigByType(int titanType) {
            return this.titanTypeMap.get(titanType);
        }
    }
}
