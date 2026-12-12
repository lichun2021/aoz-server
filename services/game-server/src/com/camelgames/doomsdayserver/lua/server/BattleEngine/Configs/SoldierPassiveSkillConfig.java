package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import com.camelgames.doomsdayserver.configs.PassiveSpellConf;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierPropertyType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRegion;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;

public strictfp class SoldierPassiveSkillConfig {
    protected Map<Integer, SoldierPassiveSkill> skills = new HashMap<>();

    public void FromMp(List<PassiveSpellConf> mp) {
        for (PassiveSpellConf conf : mp) {
            SoldierPassiveSkill passiveSkill = new SoldierPassiveSkill();
            passiveSkill.FromMp(conf);
            skills.put(passiveSkill.getGid(), passiveSkill);
        }
    }

    public SoldierPassiveSkill GetSkillById(int gid) {
        return skills.get(gid);
    }

    public static void PrepareSoldier(WarriorPBConfig item, boolean isSoldier) {
        if (isSoldier) {
            if (item.propertyRatios == null || item.sideRatios == null) {
                item.propertyRatios = new TreeMap<>();
                item.sideRatios = new BattleConfig.SideRatios();
                item.sideRatios.attack = new TreeMap<>();
                item.sideRatios.defend = new TreeMap<>();
                for (SoldierPropertyType v: SoldierPropertyType.values()) {
                    item.propertyRatios.put(v, 1d);
                    item.sideRatios.attack.put(v, 1d);
                    item.sideRatios.defend.put(v, 1d);
                }
            }
        }
        /*
        if (item.damageRatioOnRegions == null) {
            item.damageRatioOnRegions = new TreeMap<>();
            for (SoldierRegion v : SoldierRegion.values()) {
                item.damageRatioOnRegions.put(v, 0d);
            }
        }
        */

        if (item.damageRatioOnRows == null) {
            item.damageRatioOnRows = new TreeMap<>();
            for (SoldierRow v : SoldierRow.values()) {
                item.damageRatioOnRows.put(v, 0d);
            }
        }
    }

    /**
     * Lua的代码里面只有一份 PrepareSoldier, 主要是Lua是弱类型，可以兼容这样写，Java里面需要分开
     * 
     * @param item
     */
    public static void PrepareSoldier(Warrior item) {
        /*
        if (item.damageRatioOnRegions == null) {
            item.damageRatioOnRegions = new TreeMap<>();
            for (SoldierRegion v : SoldierRegion.values()) {
                item.damageRatioOnRegions.put(v, 0d);
            }
        }
        */

        if (item.damageRatioOnRows == null) {
            item.damageRatioOnRows = new TreeMap<>();
            for (SoldierRow v : SoldierRow.values()) {
                item.damageRatioOnRows.put(v, 0d);
            }
        }
    }

    public static class SoldierPassiveSkill {
        protected int gid;
        protected TreeMap<Integer, Integer> effectdata = new TreeMap<Integer, Integer>();
        
        public void FromMp(PassiveSpellConf mp) {
            gid = mp.getGid();
            List<Integer> effects = mp.getEffects();
            for (int i = 0; i < effects.size(); i += 2) {
                int effectid = effects.get(i);
                int effectvalue = effects.get(i + 1);
                Integer oldValue = effectdata.get(effectid);
                effectdata.put(effectid, effectvalue + (oldValue != null ? oldValue : 0));
            }
        }

        public void AffectSoldier(WarriorPBConfig soldierConfig) {
            for (Entry<Integer, Integer> entry : this.effectdata.entrySet()) {
                int effectid = entry.getKey();
                double effectvalue = entry.getValue();
                double p = effectvalue / 1000d;
                {
                    SoldierPropertyType v = BattleGlobal.SoldierPropertyEffect.get(effectid);
                    if (v != null) {
                        double oldValue = soldierConfig.propertyRatios.get(v);
                        soldierConfig.propertyRatios.put(v, oldValue + p);
                    }
                }

                {
                    SoldierPropertyType v = BattleGlobal.SoldierAttackEffect.get(effectid);
                    if (v != null) {
                        double oldValue = soldierConfig.sideRatios.attack.get(v);
                        soldierConfig.sideRatios.attack.put(v, oldValue + p);
                    }
                }

                {
                    SoldierPropertyType v = BattleGlobal.SoldierDefendEffect.get(effectid);
                    if (v != null) {
                        double oldValue = soldierConfig.sideRatios.defend.get(v);
                        soldierConfig.sideRatios.defend.put(v, oldValue + p);
                    }
                }

                {
                    SoldierRegion v = BattleGlobal.TargetRegionEffect.get(effectid);
                    if (v != null) {
                        double oldValue = soldierConfig.damageRatioOnRegions.get(v);
                        soldierConfig.damageRatioOnRegions.put(v, oldValue + p);
                    }
                }

                {
                    SoldierRow v = BattleGlobal.TargetRowEffect.get(effectid);
                    if (v != null) {
                        double oldValue = soldierConfig.damageRatioOnRows.get(v);
                        soldierConfig.damageRatioOnRows.put(v, oldValue + p);
                    }
                }

            }
        }

        public int getGid() {
            return gid;
        }

    }

}
