package com.camelgames.legendwarserver.service;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWUpdateUserData;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarFighter;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTitan;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.tools.JsonUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class LegendArmyService {

    public static LegendArmyService instance;

    private GameStorageManager storageManager;

    public LegendArmyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(LegendWarArmy army) {
        storageManager.update(army);
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(army.getUserId());
        LegendMapNodeManager man = LegendMapNodeManager.getInstance(user.getJoinWarId());
        if (man != null) {
            updateViewLWUserData(army.getUserId());
        }
    }

    public void delete(LegendWarArmy army) {
        storageManager.delete(army);
    }

    public void create(LegendWarArmy army) {
        storageManager.create(army);
    }

    public List<LegendWarArmy> getArmyListByWarId(long warId) {
    	return this.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + LegendWarArmy.EntryTableName +" where war_id=" + warId, LegendWarArmy.class, new Object[] {});
    }

    private LegendWarArmy getArmy(long uid) {
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(uid);
        if(user != null) {
        	LegendMapNodeManager.getInstance(user.getJoinWarId()).lockUser(uid);
        }
        return this.storageManager.get(LegendWarArmy.class, uid);
    }

    public LegendWarArmy getArmyWithoutLock(long uid) {
        return this.storageManager.get(LegendWarArmy.class, uid);
    }

    public Map<Integer, Integer> getUserArmySoldiers(long userId) {
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userId);
        return army.getSoldierMap();
    }

    public Map<Integer, Integer> getUserArmyWoundeds(long userId) {
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userId);
        return army.getWoundedMap();
    }

    public LegendWarArmy getUserArmy(long userId) {
        return getArmy(userId);
    }

    /**
     * 检查可用士兵 gid & count
     * 
     * @param LegendUserInfo
     *            , Map{gid,count}
     * 
     * @return true 合法
     */
    public boolean checkSoldierGidAndCount(LegendUserInfo user, Map<Integer, Integer> map) {
        boolean retBool = false;
        LegendWarArmy army = getUserArmy(user.getId());
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            retBool = army.enoughSoldierCount(ent.getKey(), ent.getValue());
            if (!retBool) {
                return false;
            }
        }
        return retBool;
    }

    public void addSoldiers(LegendUserInfo user, Map<Integer, Integer> map, String logName) {
        if (map == null) {
            return;
        }
        LegendWarArmy army = getUserArmy(user.getId());
        army.addSoldiers(map);
        update(army);
        LoggerService.logSoldiers(logName, user.getId(), map, "add_soldier", army.toString());
    }

    private void removeSoldiers(LegendUserInfo user, Map<Integer, Integer> map) {
        LegendWarArmy army = getUserArmy(user.getId());
        army.removeSoldiers(map);
        update(army);
    }

    public int getUserArmyFightPower(LegendUserInfo user) {
        int result = 0;
        LegendWarArmy army = getUserArmy(user.getId());
        result = WarriorConfManager.getInstance().getWarriorPower(army.getSoldierMap());
        return result;
    }

    public void addWoundedSoldiers(LegendUserInfo user, Map<Integer, Integer> map) {
        LegendWarArmy army = getUserArmy(user.getId());
        army.addWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "add_wounded", army.toString());
    }

    public void cureWoundedSoldiers(LegendUserInfo user, Map<Integer, Integer> map) {
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(map);
        Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);
        LegendArmyService.instance.addSoldiers(user, soldiers, "hospitalHarvest");
        LegendArmyService.instance.addPuppets(user, puppets);
        LegendArmyService.instance.removeWoundedSoldiers(user, map);
    }

    public void removeWoundedSoldiers(LegendUserInfo user, Map<Integer, Integer> map) {
        LegendWarArmy army = getUserArmy(user.getId());
        army.removeWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "remove_wounded", army.toString());
    }

    public LegendWarTroop createTroop(LegendUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        LegendWarArmy army = getUserArmy(userInfo.getId());
        List<LegendWarTitan> titans = LegendTitanService.instance.getTitans(userInfo.getId());
        List<LegendWarFighter> fighters = LegendFighterService.instance.getFighters(userInfo.getId());
        Map<Integer, Integer> allSoldiers = new HashMap<Integer, Integer>();
        if (soldiers != null) {
            removeSoldiers(userInfo, soldiers);
            for(Entry<Integer, Integer> entry : soldiers.entrySet()) {
                if (GlobalType.isTitan(entry.getKey())) {
                    for (LegendWarTitan titan : titans) {
                        if(titan.getGid() == entry.getKey() && titan.isTitanIdle()) {
                            allSoldiers.put(titan.getGid(), 1);
                        }
                    }
                } else if (GlobalType.isFighter(entry.getKey())) {
                    if (fighterId != null) {
                        for (LegendWarFighter fighter : fighters) {
                            if (fighter.getGameFighterId() == fighterId && fighter.getGid() == entry.getKey() && fighter.isIdle()) {
                                allSoldiers.put(fighter.getGid(), 1);
                            }
                        }
                    }
                } else {
                    allSoldiers.put(entry.getKey(), entry.getValue());
                }
            }
        }

        LegendWarTroop troopInfo = new LegendWarTroop(allSoldiers);
        troopInfo.setUserId(userInfo.getId());
        troopInfo.setFighterId(fighterId);
        troopInfo.setMarchSpeed(marchSpeed);
        troopInfo.setWarId(army.getWarId());
        troopInfo.setMarchPveRate(marchPveRate);
        troopInfo.setPower(power);
        troopInfo.setTroopPowerLimit(troopPowerLimit);
        LegendTroopService.instance.create(troopInfo);
        for(LegendWarTitan titan : titans) {
        	if (titan != null && allSoldiers.containsKey(titan.getGid())) {
        		LegendTitanService.instance.titanToBattle(titan, troopInfo.getId());
            }
        }
        if (fighterId != null) {
            LegendWarFighter exFighter = LegendFighterService.instance.getFighter(userInfo.getId(), fighterId);
            if (exFighter != null && allSoldiers.containsKey(exFighter.getGid())) {
                LegendFighterService.instance.FighterToTroop(exFighter, troopInfo.getId());
            }
        }
        if (LegendPetService.instance.soldiersConstainsPet(allSoldiers)) {
            LegendPetService.instance.petToBattle(userInfo.getId(), troopInfo.getId());
        }
        updateViewLWUserData(userInfo.getId());
        LoggerService.debug("troop {} use soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(allSoldiers), army.toString());
        LoggerService.logSoldiers(userInfo.getId(), allSoldiers, "use soldiers", String.valueOf(troopInfo.getId()), army.toString());
        return troopInfo;
    }

    public void addPuppets(LegendUserInfo user, Map<Integer, Integer> puppets) {
        if (puppets == null) {
            return;
        }
        LegendWarArmy army = getUserArmy(user.getId());
        army.addPuppets(puppets);
        LegendArmyService.instance.update(army);
    }

    public void returnTroopSoldiers(LegendWarTroop troopInfo) {
        LegendUserInfo user = LegendService.instance.findLegendUser(troopInfo.getUserId());
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(troopInfo.getSoldiers());
        Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);

        if (puppets != null && !puppets.isEmpty()) {
            addPuppets(user, puppets);
            LoggerService.logSoldiers(user.getId(), puppets, "return puppets", String.valueOf(troopInfo.getId()));
            LoggerService.debug("troop {} return puppets {}", troopInfo.getId(), JsonUtils.toString(puppets));
        }
        if (!soldiers.isEmpty()) {
            LegendWarArmy army = getUserArmy(user.getId());
            if(army != null) {
            	 army.addSoldiers(soldiers);
                 update(army);
                 LoggerService.logSoldiers(user.getId(), soldiers, "return soldiers", String.valueOf(troopInfo.getId()), army.toString());
                 LoggerService.debug("troop {} return soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(soldiers), army.toString());
            }
        }
    }

    public int getUserPuppetPower(LegendUserInfo user) {
        LegendWarArmy army = getUserArmy(user.getId());
        return WarriorConfManager.getInstance().getWarriorPower(army.getPuppetMap());
    }

    public ViewLWUpdateUserData createViewLWUserData(long userId) {
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
        if(city == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",userId);
        }
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userId);
        LegendWar war = LegendService.instance.findLegendWar(army.getWarId());
        ViewLWUpdateUserData view = new ViewLWUpdateUserData();
        view.army = GameUtility.convertMapToIntList(army.getSoldierMap());
        view.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
        view.treatment = GameUtility.convertMapToIntList(army.getTreatmentMap());
        view.treatmentTime = army.getTimeLeft();
        view.puppet = GameUtility.convertMapToIntList(army.getPuppetMap());
        WorldLegendUser wu = WorldLegendUserManager.getInstance().getUserRead(userId);
        view.maxHp = wu.getMaxHp();
        view.curHp = wu.getCurHp();
        view.coupons = LegendWarFlagService.instance.getCoupons(army.getWarId(), userId, war.getStatus());
        view.itemBuffs = LegendBuffService.instance.findTimeBuffs(war.getId(), userId);
        view.attackBuffs = LegendBuffService.instance.findAttackBuffs(war.getId(), userId);
        if (city.hasPet()) {
            view.petIdle = city.isPetIdle() ? 1 : 0;
        } else {
            view.petIdle = 0;
        }
        view.taskNum = LegendWarTaskService.instance.getTaskNum(userId);
        view.titanStates = LegendTitanService.instance.getTitanState(userId);
        view.fighterStates = LegendFighterService.instance.getFighterState(userId);
        return view;
    }

    public void updateViewLWUserData(long userId) {
        RPCLWUpdateUserData.Response msg = new RPCLWUpdateUserData.Response();
        msg.userData = createViewLWUserData(userId);
        msg.userId = userId;
        msg.success = true;
        WorldLegendMessageManager.instance.sendToUser(userId, msg);
    }

    public LegendWarArmy enterMap(ViewLWEnterData enterData) {
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(enterData.userId);
        if (army == null) {
            army = new LegendWarArmy();
            army.setUserId(enterData.userId);
            army.setWarId(enterData.warId);
            army.addSoldiers(GameUtility.convertIntListToMap(enterData.soldiers));
            army.addPuppets(GameUtility.convertIntListToMap(enterData.puppets));
            this.create(army);
        } else {
            if (army.getWarId() != enterData.warId) {
                army.setWarId(enterData.warId);
                army.addSoldiers(GameUtility.convertIntListToMap(enterData.soldiers));
                army.addPuppets(GameUtility.convertIntListToMap(enterData.puppets));
                this.update(army);
            }
        }
        return army;
    }

    public Map<Integer, Integer> getPuppetMap(long userId) {
        LegendWarArmy army = LegendArmyService.instance.getUserArmy(userId);
        if (army == null) {
            return new HashMap<Integer, Integer>();
        }
        return army.getPuppetMap();
    }

}