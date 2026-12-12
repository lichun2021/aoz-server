package com.camelgames.doomsdayserver.lua.server;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleLogicManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.ArmamentSkillConfs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.BattleGlobalConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.BioTechSpellConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.GVGItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.HeroSuperSpellConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.SoldierUpdateSkillConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.TKItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.TowerSpellConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.OccupiedWarConfigs.OWItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierActiveSkillConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierPassiveSkillConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SurvivalConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanEquipSkillConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.WarPlaneTechConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.TypeUnit;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.UnitData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class BattleMain {
    public static WarriorPBConfigs warriors = new WarriorPBConfigs();
    public static SoldierActiveSkillConfig soldierActiveSkills = new SoldierActiveSkillConfig();
    public static SoldierPassiveSkillConfig soldierPassiveSkills = new SoldierPassiveSkillConfig();
    public static SoldierBuffConfig soldierBuffs = new SoldierBuffConfig();
    public static TowerSpellConfigs towerSpells = new TowerSpellConfigs();
    public static HeroSuperSpellConfigs heroSuperSpells = new HeroSuperSpellConfigs();
    public static BioTechSpellConfigs bioTechSpells = new BioTechSpellConfigs();
    public static TitanTechConfigs titanTechs = new TitanTechConfigs();
    public static SoldierUpdateSkillConfigs soldierUpdateSkillConfig = new SoldierUpdateSkillConfigs();
    public static ArmamentSkillConfs armamentSkillConfs = new ArmamentSkillConfs();
    public static GVGItemConfigs gvgItemConfigs = new GVGItemConfigs();
    public static TitanEquipSkillConfigs titanEquipSkillConfigs = new TitanEquipSkillConfigs();

    public static TKItemConfigs tkItemConfigs = new TKItemConfigs();
    public static WarPlaneTechConfigs warPlaneTechConfigs = new WarPlaneTechConfigs();
    public static BattleGlobalConfig globalConfig = new BattleGlobalConfig();

    public static SurvivalConfigs survivalConfigs = new SurvivalConfigs();
    public static OWItemConfigs occupiedWarItemConfig = new OWItemConfigs();
    
    public static void loadConfig(Conf data) {
        soldierPassiveSkills.FromMp(data.getPassiveSpellConfs());
        warriors.FromMp(data.getWarriorConfs(), soldierPassiveSkills);
        soldierActiveSkills.FromMp(data.getActiveSpellConfs());
        soldierBuffs.FromMp(data.getSpellBuffConfs());
        towerSpells.FromMp(data.getDefenceTowerSpellConfs());
        heroSuperSpells.FromMp(data.getHeroActiveSkillConfs());
        bioTechSpells.FromMp(data.getZombieSoliderSkillConfs());
        titanTechs.FromMp(data.getTitanConfs().getBuildings());
        soldierUpdateSkillConfig.FromMp(data.getWarriorAddSkillConfs());

        armamentSkillConfs.FromMp(data.getArmamentSkillConfs(), soldierBuffs);
        gvgItemConfigs.FromMp(data.getGvgItemConfs());
        titanEquipSkillConfigs.FromMp(data.getTitanEquipSkillsConfs());
        tkItemConfigs.FromMp(data.getTKItemConfs());
        warPlaneTechConfigs.FromMp(data.getFighterConfs().getFighterSkillConfMap());
        globalConfig.FromMp(data.getGlobalConf());
        survivalConfigs.FromMp(data.getRoyalWarItemConfs());
        occupiedWarItemConfig.FromMp(data.getSurvivalWarItemConfs());
        
        BattleConfigManager.Initiate(0, warriors.configs, soldierActiveSkills, soldierPassiveSkills, soldierUpdateSkillConfig, soldierBuffs, towerSpells,
                heroSuperSpells, bioTechSpells, titanTechs, armamentSkillConfs, gvgItemConfigs, titanEquipSkillConfigs, tkItemConfigs, warPlaneTechConfigs, survivalConfigs,
                occupiedWarItemConfig, globalConfig);
    }

    public static RPCBattleFight.Response fight(RPCBattleFight.Request battleRequest) {
        BattleData battleData = battleRequest.battleData;
        int fightTime = battleRequest.fightTime;

        RPCBattleFight.Response ret = new RPCBattleFight.Response();
        
        final List<BattleTroopData> joinedTroops = new ArrayList<BattleTroopData>();
        final Map<Long, Map<Integer, Double>> quitedSoldiers = new TreeMap<Long, Map<Integer, Double>>();
        BattleLogicManager battleLogicManager = new BattleLogicManager();
        BattleManager battleManager = battleLogicManager.battleManager;
        
        battleLogicManager.onTroopArrive.Add(new EventHandler.Handler(battleLogicManager.onTroopArrive) {
            
            @Override
            public void Handle(Object... args) {
                List<BattleTroopData> troops =(List<BattleTroopData>) args[0];
                for (BattleTroopData troop: troops) {
                    joinedTroops.add(troop.getCopyForBattleEngine());
                }
            }
        });

        battleLogicManager.onUserRetreat.Add(new EventHandler.Handler(battleLogicManager.onUserRetreat) {
            
            @Override
            public void Handle(Object... args) {
                BattleRetreatUser quitUser = (BattleRetreatUser) args[0];
                List<UnitData> removeUnits = (List<UnitData>) args[1];
                //local removeData = {}; 看上去似乎定义了没有用
                long userId = quitUser.userId;
                
                for (UnitData removeUnit: removeUnits) {
                    for (TypeUnit typeUnit: removeUnit.typeUnits) {
                        if (!quitedSoldiers.containsKey(userId)) {
                            quitedSoldiers.put(userId, new TreeMap<>());
                        }
                        
                        if (!quitedSoldiers.get(userId).containsKey(typeUnit.gid)) {
                            quitedSoldiers.get(userId).put(typeUnit.gid, 0d);
                        }
                        double newCount = quitedSoldiers.get(userId).get(typeUnit.gid) + typeUnit.count;
                        //                        if (Math.abs(newCountInt - newCount) > 1e-6) {
                        //                            //                            throw new RuntimeException(); //Java这一层加的保护
                        //                        }
                        quitedSoldiers.get(userId).put(typeUnit.gid, newCount);
                    }
                }
            }
        });
        
        battleLogicManager.Fight(battleData);
        
        ret.battleData =fightWithTime(battleLogicManager, fightTime);
        ret.battleData.scores = BattleData.transformScoreMapCopyForBattleEngine(battleLogicManager.scores);
        ret.battleData.specialArmyDamageSource = BattleData.getCopyForBattleEngine(battleLogicManager.specialArmyDamageSource);
        ret.battleData.joinedTroopDataList = BattleData.getCopyForBattleEngine(joinedTroops);
        ret.battleData.retreatedUserSoldiers = transferRetreatedUserSoldiers(quitedSoldiers);
        ret.finalBattleData = fightWithTime(battleLogicManager, -1);
        ret.finalBattleData.scores = BattleData.transformScoreMapCopyForBattleEngine(battleLogicManager.scores);
        ret.finalBattleData.specialArmyDamageSource = battleLogicManager.specialArmyDamageSource;
        ret.finalBattleData.joinedTroopDataList = BattleData.getCopyForBattleEngine(joinedTroops);
        ret.finalBattleData.retreatedUserSoldiers = transferRetreatedUserSoldiers(quitedSoldiers);
        ret.finalBattleData.attackerWin = battleManager.IsAttackWin();
        ret.totalTime = (int) (battleManager.frameCount * (BattleHelper.FixedFrameTime * 1000d));
        
        return ret;
    }
    
    public static Map<Long, Map<Integer, Integer>> transferRetreatedUserSoldiers(Map<Long, Map<Integer, Double>> soldiers) {
        Map<Long, Map<Integer, Integer>> copy = new TreeMap<>();
        for (Entry<Long, Map<Integer, Double>> entry : soldiers.entrySet()) {
            TreeMap<Integer, Integer> soldierMap = new TreeMap<>();
            for (Entry<Integer, Double> gidAndCount : entry.getValue().entrySet()) {
                int count = (int) gidAndCount.getValue().doubleValue();
                if (count > 0) {
                    soldierMap.put(gidAndCount.getKey(), count);
                }
            }
            copy.put(entry.getKey(), new TreeMap<Integer, Integer>(soldierMap));
        }
        return copy;
    }
    

    public static BattleData fightWithTime(BattleLogicManager battleLogicManager, double fightTime) {
        double iterTime = BattleHelper.FixedFrameTime;
    
        boolean fightToEnd = (fightTime == -1d);
        do {
            battleLogicManager.Update(iterTime);
            if (!fightToEnd) {
                if (fightTime < 0) {
                    break;
                }
                fightTime = fightTime - iterTime * 1000d;
            }                 
        } while (!battleLogicManager.battleManager.IsFinished());
        BattleData battleData = battleLogicManager.battleData.getCopyForBattleEngine();
        battleData.marchingTroops = BattleData.getCopyForBattleEngine(battleLogicManager.marchingTroops);
        battleData.enteringTroops = BattleData.getCopyForBattleEngine(battleLogicManager.enteringTroops);
        battleData.retreatUsers = BattleData.getRetreatUserCopyForBattleEngine(battleLogicManager.retreatingUsers);
        battleData.leftBossHpRate = battleLogicManager.battleManager.defenceArmy.GetLeftBossHp();
        battleData.leftAttackBossHpRate = battleLogicManager.battleManager.attackArmy.GetLeftBossHp();
        battleData.worldBossDamager = battleLogicManager.worldDamage;
        battleData.attackTitanHp = new TreeMap<>();
        battleData.attackTitanHp.put(DWarriorType.Titan_Empress.id(), battleLogicManager.battleManager.attackArmy.GetWarriorLeftHpRate(DWarriorType.Titan_Empress));
        battleData.attackTitanHp.put(DWarriorType.Titan_Bison.id(), battleLogicManager.battleManager.attackArmy.GetWarriorLeftHpRate(DWarriorType.Titan_Bison));
        

        //-- battleData.snap = battleLogicManager.battleManager:GetSnap():ToMp()
        //battleData.prepareTime = BattleLogicManager.prepareTime; 消息协议里面没有定义prepareTime
        /*
        for k,v in pairs(battleLogicManager.battleData) do
            if battleData[k] == nil then
                battleData[k] = v
            end
        end 
        for k,v in pairs(battleLogicManager.battleData.snap) do
            if battleData.snap[k] == nil then
                battleData.snap[k] = v
            end
        end 
        */
        return battleData;
    }
}
