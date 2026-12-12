package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal;

public strictfp class ArmamentSkillConfs {
    private static SoldierBuffConfig soldierBuffConfigs;

    public static strictfp class ArmamentSkillLevelConf {
        public Integer buffGid = null;
        public List<Integer> spEffects;
        public Map<Integer, Integer> effects;
        public int level;
        public int power;

        public void FromMp(com.camelgames.doomsdayserver.configs.ArmamentSkillConf.ArmamentSkillLevelConf mp, boolean isSp) {
            if (isSp) {
                if (ArmamentSkillConfs.soldierBuffConfigs.GetBuffById(mp.getEffects().get(0)) != null) { //Lua下标从1开始
                    this.buffGid = mp.getEffects().get(0); //Lua下标从1开始
                }
                this.spEffects = mp.getEffects(); //         --first value second other
            } else {
                this.effects = BattleGlobal.ListToTable(mp.getEffects());
            }
            this.level = mp.getLevel();
            this.power = mp.getPower();
        }
    }

    public static strictfp class ArmamentSkillConf {
        public int gid;
        public int effectType;
        public Map<Integer, ArmamentSkillLevelConf> levelConfs;
        public int sort;
        public int type;

        public void FromMp(com.camelgames.doomsdayserver.configs.ArmamentSkillConf mp) {
            this.gid = mp.getGid();
            this.levelConfs = new TreeMap<Integer, ArmamentSkillConfs.ArmamentSkillLevelConf>();
        
            this.effectType = mp.getEffectType();
        
            for (com.camelgames.doomsdayserver.configs.ArmamentSkillConf.ArmamentSkillLevelConf lv_conf:mp.getLevelConfs()) {
                ArmamentSkillLevelConf skillLevelConf = new ArmamentSkillLevelConf();
                skillLevelConf.FromMp(lv_conf, this.effectType == 2);
                this.levelConfs.put(skillLevelConf.level, skillLevelConf);
            }
            this.sort = mp.getSort();
            this.type = mp.getType();
        }

        public ArmamentSkillLevelConf GetConfigByLevel(int level) {
            return this.levelConfs.get(level);
        }
    }

    public List<ArmamentSkillConf> configs;
    public Map<Integer, ArmamentSkillConf> gidConfigs;

    public void FromMp(List<com.camelgames.doomsdayserver.configs.ArmamentSkillConf> mp, SoldierBuffConfig soldierBuffs) {
        soldierBuffConfigs = soldierBuffs;
    
        this.configs = new ArrayList<ArmamentSkillConfs.ArmamentSkillConf>();
        this.gidConfigs = new TreeMap<>();
        if (mp != null) {
            for (com.camelgames.doomsdayserver.configs.ArmamentSkillConf conf:mp){
                ArmamentSkillConf skillConf = new ArmamentSkillConf();
                skillConf.FromMp(conf);
                this.configs.add(skillConf);
                this.gidConfigs.put(skillConf.gid, skillConf);
            }
        }
    }

    public ArmamentSkillConf GetConfig(int gid) {
        return this.gidConfigs.get(gid);
    }
}
