package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.BattleGlobalConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.BioTechSpellConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.BioTechSpellConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.GVGItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.HeroSuperSpellConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.HeroSuperSpellConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.SoldierUpdateSkillConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.SoldierUpdateSkillConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.TKItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.TowerSpellConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.TowerSpellLevelConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.OccupiedWarConfigs.OWItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierActiveSkillConfig.SoldierActiveSkill;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig.SoldierBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierPassiveSkillConfig.SoldierPassiveSkill;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanEquipSkillConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanEquipSkillConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanTechConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanTechLevelConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.WarPlaneTechConfigs.WarPlaneTechConfig;

import java.util.List;
import java.util.Map;

public strictfp class BattleConfigManager {
    protected static int versionId = 0;

    public static Map<Integer, WarriorPBConfig> warriorConfigs;
    public static SoldierActiveSkillConfig soldierActiveSkillConfigs;
    public static SoldierPassiveSkillConfig soldierPassiveSkillConfigs;
    public static SoldierUpdateSkillConfigs soldierUpdateSkillConfigs;
    public static SoldierBuffConfig soldierBuffConfigs;
    public static TowerSpellConfigs towerSpellConfigs;
    public static HeroSuperSpellConfigs heroSpellConfigs;
    public static BioTechSpellConfigs bioTechSpellConfigs;
    public static TitanTechConfigs titanTechConfigs;
    public static ArmamentSkillConfs armorConfigs;
    public static GVGItemConfigs gvgSpellConfigs;
    public static TitanEquipSkillConfigs titanEquipSpellConfigs;

    public static TKItemConfigs tkSpellConfigs;
    public static WarPlaneTechConfigs warPlaneTechConfigs;

    public static BattleGlobalConfig battleGlobalConfig;
    public static SurvivalConfigs survivalConfigs;
    public static OWItemConfigs occupiedWarConfigs;


    public static void Initiate(int vId, Map<Integer, WarriorPBConfig> warriorPBConfigs, SoldierActiveSkillConfig soldierActiveSkillConfig,
            SoldierPassiveSkillConfig soldierPassiveSkillConfig, SoldierUpdateSkillConfigs soldierUpdateSkillConfig, SoldierBuffConfig soldierBuffConfig,
            TowerSpellConfigs towerSpellConfig, HeroSuperSpellConfigs heroSpellConfig, BioTechSpellConfigs bioTechSpellConfig,
            TitanTechConfigs titanTechConfig, ArmamentSkillConfs armorConfig, GVGItemConfigs gvgSpellConfig, TitanEquipSkillConfigs titanEquipSpellConfig,
                                TKItemConfigs tkItemConfig, WarPlaneTechConfigs warPlaneTechConfig, SurvivalConfigs survivalItemConfig, OWItemConfigs occupiedWarItemConfig,
                                BattleGlobalConfig globalConfig) {
        warriorConfigs = warriorPBConfigs;
        soldierActiveSkillConfigs = soldierActiveSkillConfig;
        soldierPassiveSkillConfigs = soldierPassiveSkillConfig;
        soldierUpdateSkillConfigs = soldierUpdateSkillConfig;
        soldierBuffConfigs = soldierBuffConfig;
        towerSpellConfigs = towerSpellConfig;
        heroSpellConfigs = heroSpellConfig;
        bioTechSpellConfigs = bioTechSpellConfig;
        titanTechConfigs = titanTechConfig;
        armorConfigs = armorConfig;
        gvgSpellConfigs = gvgSpellConfig;
        titanEquipSpellConfigs = titanEquipSpellConfig;
        tkSpellConfigs = tkItemConfig;
        warPlaneTechConfigs = warPlaneTechConfig;
        survivalConfigs = survivalItemConfig;
        occupiedWarConfigs = occupiedWarItemConfig;
        battleGlobalConfig = globalConfig;
    }

    public static WarriorPBConfig GetWarriorConfig(int warriorGid) {
        return warriorConfigs.get(warriorGid);
    }

    public static SoldierActiveSkill GetSoldierActiveSkillConfig(int skillgid) {
        return soldierActiveSkillConfigs.GetSkillById(skillgid);
    }

    public static SoldierPassiveSkill GetSoldierPassiveSkillConfig(int skillgid) {
        return soldierPassiveSkillConfigs.GetSkillById(skillgid);
    }

    public static SoldierUpdateSkillConfig GetSoldierUpdateSkillConfig(int skillGid) {
        return soldierUpdateSkillConfigs.GetConfig(skillGid);
    }

    public static SoldierBuff GetSoldierSkillBuffConfig(int buffgid) {
        return soldierBuffConfigs.GetBuffById(buffgid);
    }

    public static List<TowerSpellLevelConfig> GetTowerSpellConfig(int gid) {
        return towerSpellConfigs.GetSpellConfig(gid);
    }

    public static HeroSuperSpellConfig GetHeroSpellConfig(int gid) {
        return heroSpellConfigs.GetConfig(gid);
    }

    public static BioTechSpellConfig GetBioTechSpellConfig(int gid) {
        return bioTechSpellConfigs.GetConfig(gid);
    }
    
    public static TitanTechConfig GetTitanTechConfigByGid(int gid) {
        return titanTechConfigs.GetConfigByGid(gid);
    }

    public static TitanTechLevelConfig GetTitanTechConfigByGidAndLevel(int gid, int level) {
        return titanTechConfigs.GetConfigByGidAndLevel(gid, level);
    }

    public static ArmamentSkillConfs GetArmorConfigs() {
        return armorConfigs;
    }

    public static GVGItemConfigs GetGVGSpellConfigs() {
        return gvgSpellConfigs;
    }
    
    public static TitanEquipSkillConfig GetTitanEquipSpellConfigByGid(int gid) {
        return titanEquipSpellConfigs != null ? titanEquipSpellConfigs.GetConfigByGid(gid) : null;
    }

    public static TKItemConfigs GetTKSpellConfigs() {
        return tkSpellConfigs;
    }

    public static BattleGlobalConfig GetGlobalConfig() {
        return battleGlobalConfig;
    }

    public static WarPlaneTechConfig GetWarPlaneTechConfigByGid(int gid) {
        return warPlaneTechConfigs.GetConfigByGid(gid);
    }

    public static SurvivalConfigs GetSurvivalSpellConfigs() {
        return survivalConfigs;
    }

    public static OWItemConfigs GetOccupiedWarSpellConfigs() {
        return occupiedWarConfigs;
    }

}
