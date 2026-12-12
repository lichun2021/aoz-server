package com.camelgames.survialwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.SurvivalTaskStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquipSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkill;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAirdrop;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagTask;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarInspire;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWEnterData;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.bean.SurvivalWarFighter;
import com.camelgames.survialwarserver.bean.SurvivalWarFighterSkill;
import com.camelgames.survialwarserver.bean.SurvivalWarFighterSkin;
import com.camelgames.survialwarserver.bean.SurvivalWarTitan;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SurvivalArmyService {
    public static SurvivalArmyService instance;

    private GameStorageManager storageManager;

    public SurvivalArmyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public SurvivalWarArmy getArmyWithoutLock(long uid) {
        return this.storageManager.get(SurvivalWarArmy.class, uid);
    }

    public void updateViewSWUserData(long userId) {
        ViewSWUpdateUserData view = createViewSWUserData(userId);
        if (view == null) {
            LoggerService.debug("updateViewSWUserData user is null" + userId);
            return;
        }
        RPCSWUpdateUserData.Response msg = new RPCSWUpdateUserData.Response();
        msg.userData = view;
        msg.userId = userId;
        msg.success = true;
        WorldSurvivalMessageManager.instance.sendToUser(userId, msg);
    }

    public ViewSWUpdateUserData createViewSWUserData(long userId) {
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        if (army == null) {
            return null;
        }
        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(army.getWarId());
        SurvivalWar survivalWar = SurvivalService.instance.findSurvivalWar(army.getWarId());
        
        ViewSWUpdateUserData view = new ViewSWUpdateUserData();
        view.allArmy = GameUtility.convertMapToIntList(army.getAllSoldierMap());
        view.army = GameUtility.convertMapToIntList(army.getSoldierMap());
        view.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
        view.treatment = GameUtility.convertMapToIntList(army.getTreatmentMap());
        view.treatmentTime = army.getTimeLeft();
        WorldSurvivalUser wu = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        // view.maxHp = wu.getMaxHp();
        // view.curHp = wu.getCurHp();
//        view.coupons = SurvivalWarFlagService.instance.getCoupons(city.getWarId(), userId, war.getStatus());
//        view.itemBuffs = SurvivalBuffService.instance.findTimeBuffs(war.getId(), userId);
//        view.attackBuffs = SurvivalBuffService.instance.findAttackBuffs(war.getId(), userId);
        view.titanStates = SurvivalTitanService.instance.getTitanState(userId);
        view.fighterStates = SurvivalFighterService.instance.getFighterState(userId);
        SurvivalWarInspire inspire = SurvivalService.instance.findSurvivalWarInspire(war.getId(),army.getAllianceId());
        int inspireAddTroopLimit = 0;
        if(inspire != null) {
        	LoggerService.debug("createViewSWUserData userId:{},inspireCount:{}",userId,inspire.getInspireCount());
        	inspireAddTroopLimit = SurvivalWarConfManager.getInstance().getInspireValue(inspire.getInspireCount(), TechEffectType.troopSoldierExtraLimit.id());
        	view.inspireAddTroopLimit = inspireAddTroopLimit;
        	view.inspireCount = inspire.getInspireCount();
        }
//        view.curStatus = survivalWar.getWarStatus().id();
//        view.curEndTime = survivalWar.getCurRWEndtime(survivalWar.getStatus());
        
        List<SurvivalWarAirdrop> survivalWarAirdrops = SurvivalService.instance.getAirdrops(userId, war.getId());
        if(!survivalWarAirdrops.isEmpty()) {
        	view.airdrops = Lists.newArrayList();
        	for(SurvivalWarAirdrop airdrop : survivalWarAirdrops) {
        		view.airdrops.add(airdrop.toView());
        	}
        }
        // ViewUserSimple userRankInfo = SurvivalService.instance.userRank(war, userId).info;
        // if (userRankInfo != null) {
        //     view.rankIndex = userRankInfo.commonRankIndex == null ? 0 : userRankInfo.commonRankIndex;
        // }
        List<SurvivalWarFlagTask> tasks = SurvivalWarFlagService.instance.findTasks(userId, war.getId());
        Optional<SurvivalWarFlagTask> unRewardTask = tasks.stream().filter(task -> task.getStatus().equals(SurvivalTaskStatus.Finish)).findFirst();
        view.userStageRewardTip = unRewardTask.isPresent();
        List<SurvivalWarFlagTask> rewardedTasks = tasks.stream().filter(task -> task.getStatus().equals(SurvivalTaskStatus.Reward)).collect(Collectors.toList());
        view.userStageRewardFinished = rewardedTasks.size() == tasks.size();
        return view;
    }

    public SurvivalWarArmy getUserArmy(long userId) {
        return getArmy(userId);
    }

    private SurvivalWarArmy getArmy(long uid) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(uid);
//        if (user != null) {
//            SurvivalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField()).lockUser(uid);
//        }
        return this.storageManager.get(SurvivalWarArmy.class, uid);
    }

    public void delete(SurvivalWarArmy army) {
        storageManager.delete(army);
    }

    public List<SurvivalWarArmy> getArmyListByWarId(long warId) {
        return this.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + SurvivalWarArmy.EntryTableName + " where war_id=" + warId, SurvivalWarArmy.class,
                new Object[] {});
    }
    
    public List<SurvivalWarArmy> getArmyListByAllianceId(long alliacneId) {
        return this.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + SurvivalWarArmy.EntryTableName + " where alliance_id=" + alliacneId, SurvivalWarArmy.class,
                new Object[] {});
    }
    
    public SurvivalWarTroop createTroop(SurvivalUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit,List<Integer> itemGids) {
        SurvivalWarArmy army = getUserArmy(userInfo.getId());
        Map<Integer, Integer> allSoldiers = new HashMap<Integer, Integer>();
        if (soldiers != null) {
            removeSoldiers(userInfo, soldiers);
            allSoldiers.putAll(soldiers);
        }
        List<SurvivalWarTitan> titans = SurvivalTitanService.instance.getTitans(userInfo.getId());

        SurvivalWarTroop troopInfo = new SurvivalWarTroop(allSoldiers);
        troopInfo.setUserId(userInfo.getId());
        troopInfo.setFighterId(fighterId);
        troopInfo.setMarchSpeed(marchSpeed);
        troopInfo.setWarId(army.getWarId());
        troopInfo.setMarchPveRate(marchPveRate);
        troopInfo.setPower(power);
        troopInfo.setTroopPowerLimit(troopPowerLimit);
        if(itemGids != null && itemGids.size() > 0) {
        	troopInfo.setItemGids(itemGids);
        	LoggerService.debug("createItemTroop userId:{},troopId:{},itemGids:{}",userInfo.getId(),troopInfo.getId(),itemGids);
        }

        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(army.getWarId());
        troopInfo.setStatus(war.getStatus());
        troopInfo.setExpireTime((int)(war.getEndTime()/Time.Second));
        SurvivalTroopService.instance.create(troopInfo);

        LoggerService.debug("userId: {}, troopId:{}", userInfo.getId(), troopInfo.getId());
        for(SurvivalWarTitan titan : titans) {
            if (allSoldiers.containsKey(titan.getGid())) {
                SurvivalTitanService.instance.titanToBattle(titan, troopInfo.getId());
            }
        }
        if (fighterId != null) {
            SurvivalWarFighter rwFighter = SurvivalFighterService.instance.getFighter(userInfo.getId(), fighterId);
            if (rwFighter != null && allSoldiers.containsKey(rwFighter.getGid())) {
                SurvivalFighterService.instance.FighterToTroop(rwFighter, troopInfo.getId());
            }
        }

        LoggerService.debug("troop {} use soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(allSoldiers), army.toString());
        LoggerService.logSoldiers(userInfo.getId(), allSoldiers, "use soldiers", String.valueOf(troopInfo.getId()), army.toString());
        return troopInfo;
    }
    
    
    
    public void update(SurvivalWarArmy army) {
        storageManager.update(army);
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(army.getUserId());
        SurvivalMapNodeManager man = SurvivalMapNodeManager.getInstance(user.getJoinWarId());
        if (man != null) {
            updateViewSWUserData(army.getUserId());
        }
    }
    
    private void removeSoldiers(SurvivalUserInfo user, Map<Integer, Integer> map) {
        SurvivalWarArmy army = getUserArmy(user.getId());
        army.removeSoldiers(map);
        update(army);
    }

    public void create(SurvivalWarArmy army) {
        storageManager.create(army);
    }

//    public SurvivalWarArmy enterMap(long userId, long warId, List<Integer> soldiers) {
//        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
//        if (army == null) {
//            army = new SurvivalWarArmy();
//            army.setUserId(userId);
//            army.setWarId(warId);
//            army.addSoldiers(GameUtility.convertIntListToMap(soldiers));
//            army.addAllSoldiers(GameUtility.convertIntListToMap(soldiers));
//            this.create(army);
//        } else {
//            if (army.getWarId() != warId) {
//                army.setWarId(warId);
//                army.addSoldiers(GameUtility.convertIntListToMap(soldiers));
//                army.addAllSoldiers(GameUtility.convertIntListToMap(soldiers));
//                this.update(army);
//            }
//        }
//        WorldSurvivalUserManager.getInstance().refreshUser(userId);
//        return army;
//    }
    
    
    public SurvivalWarArmy joinWar(ViewSWEnterData enterData, SurvivalUserInfo user) {
    	long userId = enterData.userId;
    	long warId = enterData.warId;
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        if (army == null) {
            army = new SurvivalWarArmy();
            army.setUserId(userId);
            army.setWarId(warId);
            army.setAllianceId(user.getAllianceId());
            army.addSoldiers(GameUtility.convertIntListToMap(enterData.soldiers));
            army.addAllSoldiers(GameUtility.convertIntListToMap(enterData.soldiers));
            army.setMaxRallySolider(enterData.maxRallySolider);
            this.create(army);
        } else {
            if (army.getWarId() != warId) {
                army.setWarId(warId);
                army.clearSoldiers();
                army.clearAllSoldiers();
                army.addSoldiers(GameUtility.convertIntListToMap(enterData.soldiers));
                army.addAllSoldiers(GameUtility.convertIntListToMap(enterData.soldiers));
                army.clearHospital();
                army.clearWounded();
                army.setTreatCur(0);
                army.setFinishTime(0);
            }
        }
        army.setBuffs(GameUtility.convertIntListToMap(enterData.battleEffects));
        army.setUserTechs(enterData.userTechs);
        army.setTowerLevel(enterData.towerLevel);
        army.setCityLevel(enterData.cityLevel);
        army.setLeave(0);
        List<ViewTitan> viewTitans = enterData.titans;
        LoggerService.debug("Survivalwar join user:{},titans:{}",enterData.userId,viewTitans.size());
        for(ViewTitan viewTitan : viewTitans) {
            if(viewTitan.status == 1) {
                SurvivalWarTitan titan = SurvivalTitanService.instance.getTitan(enterData.userId, viewTitan.type);
                if(titan == null) {
                    titan = new SurvivalWarTitan();
                    titan.setUserId(enterData.userId);
                    titan.setType(viewTitan.type);
                    titan.setWearSkin(viewTitan.wearSkin);
                    SurvivalTitanService.instance.createTitan(titan);
                    LoggerService.debug("Survivalwar join create Titan user:{},titanType:{}",enterData.userId,viewTitan.type);
                }
                titan.setGid(viewTitan.gid);
                titan.setName(viewTitan.name);
                titan.setAdvanceLevel(viewTitan.advanceLevel);
                titan.setType(viewTitan.type);
                titan.setWearSkin(viewTitan.wearSkin);
                titan.setTroopId(0);
                List<Integer> skills = Lists.newArrayList();
                for(ViewTitanSkill viewTitanSkill : viewTitan.activeSkills) {
                    if(viewTitanSkill.active) {
                        skills.add(viewTitanSkill.gid);
                        skills.add(viewTitanSkill.level);
                    }
                }
                for(ViewTitanEquipSkill viewTitanEquipSkill : viewTitan.equipSkills) {
                    if(viewTitanEquipSkill.level >= 0) {
                        skills.add(viewTitanEquipSkill.gid);
                        skills.add(viewTitanEquipSkill.level);
                    }
                }
                titan.setSkills(skills);

                SurvivalTitanService.instance.updateTitan(titan);
            }
        }

        List<ViewFighter> viewFighters = enterData.fighters;
        if (viewFighters != null) {
            for (ViewFighter fighter : enterData.fighters) {
                if (fighter.status == 1) {
                    SurvivalWarFighter rwFighter = SurvivalFighterService.instance.getFighter(enterData.userId, fighter.id);
                    if (rwFighter == null) {
                        rwFighter = new SurvivalWarFighter();
                        rwFighter.setUserId(enterData.userId);
                        rwFighter.setGameFighterId(fighter.id);
                        rwFighter.setNumber(fighter.number);
                        rwFighter.setGid(fighter.gid);
                        rwFighter.setLevel(fighter.level);
                        rwFighter.setName(fighter.name);
                        rwFighter.setAdvance(fighter.advance);
                        rwFighter.setAdvanceNum(fighter.advanceNum);
                        rwFighter.setSkinGid(fighter.skinGid);
                        SurvivalFighterService.instance.createFighter(rwFighter);
                    } else {
                        rwFighter.setGid(fighter.gid);
                        rwFighter.setLevel(fighter.level);
                        rwFighter.setName(fighter.name);
                        rwFighter.setAdvance(fighter.advance);
                        rwFighter.setAdvanceNum(fighter.advanceNum);
                        rwFighter.setSkinGid(fighter.skinGid);
                        rwFighter.setTroopId(0);
                        SurvivalFighterService.instance.updateFighter(rwFighter);
                    }
                }
            }

            List<ViewFighterSkill> fighterSkills = enterData.fighterSkills;
            if (fighterSkills != null) {
                for (ViewFighterSkill fighterSkill : fighterSkills) {
                    SurvivalWarFighterSkill rwFighterSkill = SurvivalFighterService.instance.getFighterSkill(enterData.userId, fighterSkill.gid);
                    if (rwFighterSkill == null) {
                        rwFighterSkill = new SurvivalWarFighterSkill();
                        rwFighterSkill.setUserId(enterData.userId);
                        rwFighterSkill.setGid(fighterSkill.gid);
                        rwFighterSkill.setLevel(fighterSkill.level);
                        SurvivalFighterService.instance.createFighterSkill(rwFighterSkill);
                    } else {
                        rwFighterSkill.setLevel(fighterSkill.level);
                        SurvivalFighterService.instance.updateFightSkill(rwFighterSkill);
                    }
                }
            }

            List<ViewFighterSkin> fighterSkins = enterData.fighterSkins;
            if (fighterSkins != null) {
                for (ViewFighterSkin fighterSkin : fighterSkins) {
                    SurvivalWarFighterSkin swFighterSkin = SurvivalFighterService.instance.getFighterSkin(enterData.userId, fighterSkin.fighterId, fighterSkin.skinGid);
                    if (swFighterSkin == null) {
                        swFighterSkin = new SurvivalWarFighterSkin();
                        swFighterSkin.setUserId(enterData.userId);
                        swFighterSkin.setFighterId(fighterSkin.fighterId);
                        swFighterSkin.setSkinGid(fighterSkin.skinGid);
                        swFighterSkin.setLevel(fighterSkin.skinLevel);
                        SurvivalFighterService.instance.createFighterSkin(swFighterSkin);
                    } else {
                        swFighterSkin.setLevel(fighterSkin.skinLevel);
                        SurvivalFighterService.instance.updateFightSkin(swFighterSkin);
                    }
                }
            }
        }
        
        this.update(army);
        WorldSurvivalUserManager.getInstance().refreshUser(userId);
        
        return army;
    }
    public void addWoundedSoldiers(SurvivalUserInfo user, Map<Integer, Integer> map) {
        SurvivalWarArmy army = getUserArmy(user.getId());
        if(army == null) {
        	LoggerService.debug("army is null user:{}",user.getId());
        	return;
        }
        army.addWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "add_wounded", army.toString());
        LoggerService.debug("addWoundedSoldiers user:{},addWounded :{}, army:{}",user.getId(),map,army.toString());
    }
    
    public void returnTroopSoldiers(SurvivalWarTroop troopInfo) {
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(troopInfo.getSoldiers());

        if (!soldiers.isEmpty()) {
            SurvivalWarArmy army = getUserArmy(user.getId());
            if(army != null) {
            	 army.addSoldiers(soldiers);
                 update(army);
                 LoggerService.logSoldiers(user.getId(), soldiers, "return soldiers", String.valueOf(troopInfo.getId()), army.toString());
                 LoggerService.debug("troop {} return soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(soldiers), army.toString());
            }
        }
    }
    
    public Map<Integer, Integer> getUserArmySoldiers(long userId) {
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(userId);
        return army.getSoldierMap();
    }
    
    public SurvivalWarTroop createItemTroop(SurvivalUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, boolean addPuppets, float marchSpeed, float marchPveRate,List<Integer> itemGids) {
        SurvivalWarArmy army = getUserArmy(userInfo.getId());
        Map<Integer, Integer> allSoldiers = new HashMap<Integer, Integer>();
        if (soldiers != null) {
            removeSoldiers(userInfo, soldiers);
            allSoldiers.putAll(soldiers);
        }
        SurvivalWarTroop troopInfo = new SurvivalWarTroop(allSoldiers);
        troopInfo.setUserId(userInfo.getId());
        troopInfo.setFighterId(fighterId);
        troopInfo.setMarchSpeed(marchSpeed);
        troopInfo.setWarId(army.getWarId());
        troopInfo.setMarchPveRate(marchPveRate);
        if(itemGids != null && itemGids.size() > 0) {
        	troopInfo.setItemGids(itemGids);
        	LoggerService.debug("createItemTroop userId:{},troopId:{},itemGids:{}",userInfo.getId(),troopInfo.getId(),itemGids);
        }

        WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(army.getWarId());
        troopInfo.setStatus(war.getStatus());
//        troopInfo.setExpireTime(war.getCurRWEndtime(war.getStatus()));
        SurvivalTroopService.instance.create(troopInfo);

        List<SurvivalWarTitan> titans = SurvivalTitanService.instance.getTitans(userInfo.getId());
        for(SurvivalWarTitan titan : titans) {
            if (allSoldiers.containsKey(titan.getGid())) {
            	Assertion.isTrue(titan.isTitanIdle(), RPCErrorType.ErrorDataError, "user titan not idle uid %d titanGid  %d",userInfo.getId(), titan.getGid());
                SurvivalTitanService.instance.titanToBattle(titan, troopInfo.getId());
            }
        }
        if (fighterId != null) {
            SurvivalWarFighter rwFighter = SurvivalFighterService.instance.getFighter(userInfo.getId(), fighterId);
            if (rwFighter != null && allSoldiers.containsKey(rwFighter.getGid())) {
            	Assertion.isTrue(rwFighter.isIdle(), RPCErrorType.ErrorDataError, "user fighter not idle uid %d Gid  %d",userInfo.getId(), rwFighter.getGid());
                SurvivalFighterService.instance.FighterToTroop(rwFighter, troopInfo.getId());
            }
        }

        LoggerService.debug("troop {} use soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(allSoldiers), army.toString());
        LoggerService.logSoldiers(userInfo.getId(), allSoldiers, "use soldiers", String.valueOf(troopInfo.getId()), army.toString());
        return troopInfo;
    }

}
