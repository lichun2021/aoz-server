package com.camelgames.royalwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWUpdateUserData;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarAirdrop;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarFighter;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTitan;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoyalArmyService {
    public static RoyalArmyService instance;

    private GameStorageManager storageManager;

    public RoyalArmyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public RoyalWarArmy getArmyWithoutLock(long uid) {
        return this.storageManager.get(RoyalWarArmy.class, uid);
    }

	public void updateViewRWUserData(long userId) {
        ViewRWUpdateUserData view = createViewRWUserData(userId);
        if (view == null) {
            LoggerService.debug("updateViewRWUserData user is null" + userId);
            return;
        }
        RPCRWUpdateUserData.Response msg = new RPCRWUpdateUserData.Response();
        msg.userData = view;
        msg.userId = userId;
        msg.success = true;
        WorldRoyalMessageManager.instance.sendToUser(userId, msg);
    }

    public ViewRWUpdateUserData createViewRWUserData(long userId) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userId);
        if (city == null) {
            return null;
        }
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId);
        if (army == null) {
            return null;
        }
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(city.getWarId());
        RoyalWar royalWar = RoyalService.instance.findRoyalWar(city.getWarId());
        
        ViewRWUpdateUserData view = new ViewRWUpdateUserData();
        view.allArmy = GameUtility.convertMapToIntList(army.getAllSoldierMap());
        view.army = GameUtility.convertMapToIntList(army.getSoldierMap());
        view.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
        view.treatment = GameUtility.convertMapToIntList(army.getTreatmentMap());
        view.treatmentTime = army.getTimeLeft();
        view.puppet = GameUtility.convertMapToIntList(army.getPuppetMap());
        WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(userId);
        view.maxHp = wu.getMaxHp();
        view.curHp = wu.getCurHp();
        view.coupons = RoyalWarFlagService.instance.getCoupons(city.getWarId(), userId, war.getStatus());
        view.itemBuffs = RoyalBuffService.instance.findTimeBuffs(war.getId(), userId);
        view.attackBuffs = RoyalBuffService.instance.findAttackBuffs(war.getId(), userId);
        if (city.hasPet()) {
            view.petIdle = city.isPetIdle() ? 1 : 0;
        } else {
            view.petIdle = 0;
        }
//        view.taskNum = LegendWarTaskService.instance.getTaskNum(userId);
        view.titanStates = RoyalTitanService.instance.getTitanState(userId);
        view.fighterStates = RoyalFighterService.instance.getFighterState(userId);

        if (royalWar.inS3()) {
            view.treatCur = Math.min(ConfigManager.getInstance().getRoyalWarStageConfs().get(2).getCureLimit(), army.getTreatCur());
            view.treatEndTime = royalWar.getThirdStageTreatEndTime();
        }

        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, war.getId());
        if (flagUser != null) {
            view.isPromoted = flagUser.getUpState(royalWar.getStatus());
            view.isWatch = 0; // 由于有city数据的时候，一定是晋级状态，这里观战状态给个默认值0
        }

        view.curStatus = royalWar.getStatus().id();
        view.curEndTime = royalWar.getCurRWEndtime(royalWar.getStatus());
        
        List<RoyalWarAirdrop> royalWarAirdrops = RoyalService.instance.getAirdrops(userId, war.getId(), war.getStatus().id());
        if(royalWarAirdrops.size() > 0) {
        	view.airdrops = Lists.newArrayList();
        	for(RoyalWarAirdrop airdrop : royalWarAirdrops) {
        		view.airdrops.add(airdrop.toView());
        	}
        }
        RoyalWarInspire inspire = RoyalService.instance.getOrCreateInspire(userId, war.getId());
        if (inspire != null) {
            view.inspire = inspire.getEffects();
            int stage = RoyalWarStatus.getFight(war.getStatus());
            view.inspireCost = RoyalWarConfManager.getInstance().getInspireCost(stage - 1, inspire.getInspireCount());
        }

        return view;
    }

    public RoyalWarArmy getUserArmy(long userId) {
        return getArmy(userId);
    }

    private RoyalWarArmy getArmy(long uid) {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(uid);
        if (user != null) {
            RoyalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField()).lockUser(uid);
        }
        return this.storageManager.get(RoyalWarArmy.class, uid);
    }

    public void delete(RoyalWarArmy army) {
        storageManager.delete(army);
    }

    public List<RoyalWarArmy> getArmyListByWarId(long warId) {
        return this.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + RoyalWarArmy.EntryTableName + " where war_id=" + warId, RoyalWarArmy.class,
                new Object[] {});
    }
    
    public RoyalWarTroop createTroop(RoyalUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        RoyalWarArmy army = getUserArmy(userInfo.getId());
        Map<Integer, Integer> allSoldiers = new HashMap<Integer, Integer>();
        if (soldiers != null) {
            removeSoldiers(userInfo, soldiers);
            allSoldiers.putAll(soldiers);
        }
        List<RoyalWarTitan> titans = RoyalTitanService.instance.getTitans(userInfo.getId());
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userInfo.getId());

        RoyalWarTroop troopInfo = new RoyalWarTroop(allSoldiers);
        troopInfo.setUserId(userInfo.getId());
        troopInfo.setFighterId(fighterId);
        troopInfo.setMarchSpeed(marchSpeed);
        troopInfo.setWarId(army.getWarId());
        troopInfo.setBattleField(city.getBattleField());
        troopInfo.setMarchPveRate(marchPveRate);
        troopInfo.setPower(power);
        troopInfo.setTroopPowerLimit(troopPowerLimit);
//        troopInfo.setTotemGid(totemGid);

        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(army.getWarId());
        troopInfo.setStatus(war.getStatus());
//        troopInfo.setExpireTime(war.getCurRWEndtime(war.getStatus()));
        RoyalTroopService.instance.create(troopInfo);

        LoggerService.debug("userId: {}, troopId:{}", userInfo.getId(), troopInfo.getId());
        for(RoyalWarTitan titan : titans) {
            if (allSoldiers.containsKey(titan.getGid())) {
                RoyalTitanService.instance.titanToBattle(titan, troopInfo.getId());
            }
        }
        if (fighterId != null) {
            RoyalWarFighter rwFighter = RoyalFighterService.instance.getFighter(userInfo.getId(), fighterId);
            if (rwFighter != null && allSoldiers.containsKey(rwFighter.getGid())) {
                RoyalFighterService.instance.FighterToTroop(rwFighter, troopInfo.getId());
            }
        }

        LoggerService.debug("troop {} use soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(allSoldiers), army.toString());
        LoggerService.logSoldiers(userInfo.getId(), allSoldiers, "use soldiers", String.valueOf(troopInfo.getId()), army.toString());
        return troopInfo;
    }
    
    
    public RoyalWarTroop createItemTroop(RoyalUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, boolean addPuppets, float marchSpeed, float marchPveRate,List<Integer> itemGids) {
        RoyalWarArmy army = getUserArmy(userInfo.getId());
        Map<Integer, Integer> allSoldiers = new HashMap<Integer, Integer>();
        if (soldiers != null) {
            removeSoldiers(userInfo, soldiers);
            allSoldiers.putAll(soldiers);
        }
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(userInfo.getId());
        if (addPuppets) {
            Map<Integer, Integer> puppets = army.getPuppetMap();
            army.clearPuppet();
            RoyalArmyService.instance.update(army);
            allSoldiers.putAll(puppets);

        }

        RoyalWarTroop troopInfo = new RoyalWarTroop(allSoldiers);
        troopInfo.setUserId(userInfo.getId());
        troopInfo.setFighterId(fighterId);
        troopInfo.setMarchSpeed(marchSpeed);
        troopInfo.setWarId(army.getWarId());
        troopInfo.setBattleField(city.getBattleField());
        troopInfo.setMarchPveRate(marchPveRate);
        if(itemGids != null && itemGids.size() > 0) {
        	troopInfo.setItemGids(itemGids);
        	LoggerService.debug("createItemTroop userId:{},troopId:{},itemGids:{}",userInfo.getId(),troopInfo.getId(),itemGids);
        }

        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(army.getWarId());
        troopInfo.setStatus(war.getStatus());
//        troopInfo.setExpireTime(war.getCurRWEndtime(war.getStatus()));
        RoyalTroopService.instance.create(troopInfo);

        List<RoyalWarTitan> titans = RoyalTitanService.instance.getTitans(userInfo.getId());
        for(RoyalWarTitan titan : titans) {
            if (allSoldiers.containsKey(titan.getGid())) {
            	Assertion.isTrue(titan.isTitanIdle(), RPCErrorType.ErrorDataError, "user titan not idle uid %d titanGid  %d",userInfo.getId(), titan.getGid());
                RoyalTitanService.instance.titanToBattle(titan, troopInfo.getId());
            }
        }
        if (fighterId != null) {
            RoyalWarFighter rwFighter = RoyalFighterService.instance.getFighter(userInfo.getId(), fighterId);
            if (rwFighter != null && allSoldiers.containsKey(rwFighter.getGid())) {
            	Assertion.isTrue(rwFighter.isIdle(), RPCErrorType.ErrorDataError, "user fighter not idle uid %d Gid  %d",userInfo.getId(), rwFighter.getGid());
                RoyalFighterService.instance.FighterToTroop(rwFighter, troopInfo.getId());
            }
        }

        LoggerService.debug("troop {} use soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(allSoldiers), army.toString());
        LoggerService.logSoldiers(userInfo.getId(), allSoldiers, "use soldiers", String.valueOf(troopInfo.getId()), army.toString());
        return troopInfo;
    }
    
    public void update(RoyalWarArmy army) {
        storageManager.update(army);
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(army.getUserId());
        RoyalMapNodeManager man = RoyalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField());
        if (man != null) {
            updateViewRWUserData(army.getUserId());
        }
    }
    
    private void removeSoldiers(RoyalUserInfo user, Map<Integer, Integer> map) {
        RoyalWarArmy army = getUserArmy(user.getId());
        army.removeSoldiers(map);
        update(army);
    }

    public void create(RoyalWarArmy army) {
        storageManager.create(army);
    }

    public RoyalWarArmy enterMap(long userId, long warId, List<Integer> soldiers) {
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId);
        if (army == null) {
            army = new RoyalWarArmy();
            army.setUserId(userId);
            army.setWarId(warId);
            army.addSoldiers(GameUtility.convertIntListToMap(soldiers));
            army.addAllSoldiers(GameUtility.convertIntListToMap(soldiers));
            this.create(army);
        } else {
            if (army.getWarId() != warId) {
                army.setWarId(warId);
                army.addSoldiers(GameUtility.convertIntListToMap(soldiers));
                army.addAllSoldiers(GameUtility.convertIntListToMap(soldiers));
                this.update(army);
            }
        }
        return army;
    }
    
    public void addWoundedSoldiers(RoyalUserInfo user, Map<Integer, Integer> map) {
        RoyalWarArmy army = getUserArmy(user.getId());
        army.addWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "add_wounded", army.toString());
        LoggerService.debug("addWoundedSoldiers user:{},addWounded :{}, army:{}",user.getId(),map,army.toString());
    }
    
    public void returnTroopSoldiers(RoyalWarTroop troopInfo) {
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(troopInfo.getSoldiers());

        if (!soldiers.isEmpty()) {
            RoyalWarArmy army = getUserArmy(user.getId());
            if(army != null) {
            	 army.addSoldiers(soldiers);
                 update(army);
                 LoggerService.logSoldiers(user.getId(), soldiers, "return soldiers", String.valueOf(troopInfo.getId()), army.toString());
                 LoggerService.debug("troop {} return soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(soldiers), army.toString());
            }
        }
    }
    
    public Map<Integer, Integer> getUserArmySoldiers(long userId) {
        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(userId);
        return army.getSoldierMap();
    }

}
