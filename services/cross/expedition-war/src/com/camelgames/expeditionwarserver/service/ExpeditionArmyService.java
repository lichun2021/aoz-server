package com.camelgames.expeditionwarserver.service;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarFighter;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTitan;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

public class ExpeditionArmyService {

    public static ExpeditionArmyService instance;

    private GameStorageManager storageManager;

    public ExpeditionArmyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(ExpeditionWarArmy army) {
        storageManager.update(army);
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(army.getUserId());
        ExpeditionMapNodeManager man = ExpeditionMapNodeManager.getInstance(user.getJoinWarId());
        if (man != null) {
            updateViewEWUserData(army.getUserId());
        }
    }

    public void delete(ExpeditionWarArmy army) {
        storageManager.delete(army);
    }

    public void create(ExpeditionWarArmy army) {
        storageManager.create(army);
    }

    public List<ExpeditionWarArmy> getArmyListByWarId(long warId) {
    	return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + ExpeditionWarArmy.EntryTableName +" where war_id=" + warId, ExpeditionWarArmy.class, new Object[] {});
    }

    private ExpeditionWarArmy getArmy(long uid) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(uid);
        if (user.getJoinWarId() > 0) {
            ExpeditionMapNodeManager.getInstance(user.getJoinWarId()).lockUser(uid);
        }
        return this.storageManager.get(ExpeditionWarArmy.class, uid);
    }

    public ExpeditionWarArmy getArmyWithoutLock(long uid) {
        return this.storageManager.get(ExpeditionWarArmy.class, uid);
    }

    public Map<Integer, Integer> getUserArmySoldiers(long userId) {
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userId);
        return army.getSoldierMap();
    }

    public Map<Integer, Integer> getUserArmyWoundeds(long userId) {
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userId);
        return army.getWoundedMap();
    }

    public ExpeditionWarArmy getUserArmy(long userId) {
        return getArmy(userId);
    }

    /**
     * 检查可用士兵 gid & count
     * 
     * @param ExpeditionUserInfo
     *            , Map{gid,count}
     * 
     * @return true 合法
     */
    public boolean checkSoldierGidAndCount(ExpeditionUserInfo user, Map<Integer, Integer> map) {
        boolean retBool = false;
        ExpeditionWarArmy army = getUserArmy(user.getId());
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            retBool = army.enoughSoldierCount(ent.getKey(), ent.getValue());
            if (!retBool) {
                return false;
            }
        }
        return retBool;
    }

    public void addSoldiers(ExpeditionUserInfo user, Map<Integer, Integer> map, String logName) {
        if (map == null) {
            return;
        }
        ExpeditionWarArmy army = getUserArmy(user.getId());
        army.addSoldiers(map);
        update(army);
        LoggerService.logSoldiers(logName, user.getId(), map, "add_soldier", army.toString());
    }

    private void removeSoldiers(ExpeditionUserInfo user, Map<Integer, Integer> map) {
        ExpeditionWarArmy army = getUserArmy(user.getId());
        army.removeSoldiers(map);
        update(army);
    }

    public int getUserArmyFightPower(ExpeditionUserInfo user) {
        int result = 0;
        ExpeditionWarArmy army = getUserArmy(user.getId());
        result = WarriorConfManager.getInstance().getWarriorPower(army.getSoldierMap());
        return result;
    }

    public void addWoundedSoldiers(ExpeditionUserInfo user, Map<Integer, Integer> map) {
        ExpeditionWarArmy army = getUserArmy(user.getId());
        army.addWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "add_wounded", army.toString());
    }

    public void cureWoundedSoldiers(ExpeditionUserInfo user, Map<Integer, Integer> map) {
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(map);
        Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);
        ExpeditionArmyService.instance.addSoldiers(user, soldiers, "hospitalHarvest");
        ExpeditionArmyService.instance.addPuppets(user, puppets);
        ExpeditionArmyService.instance.removeWoundedSoldiers(user, map);
    }

    public void removeWoundedSoldiers(ExpeditionUserInfo user, Map<Integer, Integer> map) {
        ExpeditionWarArmy army = getUserArmy(user.getId());
        army.removeWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "remove_wounded", army.toString());
    }

    public ExpeditionWarTroop createTroop(ExpeditionUserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, float marchSpeed, int power, int troopPowerLimit,List<Integer> itemGids) {
        ExpeditionWarArmy army = getUserArmy(userInfo.getId());
        List<ExpeditionWarTitan> titans = ExpeditionTitanService.instance.getTitans(userInfo.getId());
        List<ExpeditionWarFighter> fighters = ExpeditionFighterService.instance.getFighters(userInfo.getId());
        Map<Integer, Integer> allSoldiers = new HashMap<Integer, Integer>();
        if (soldiers != null) {
            removeSoldiers(userInfo, soldiers);
            for(Entry<Integer, Integer> entry : soldiers.entrySet()) {
                if (GlobalType.isTitan(entry.getKey())) {
                    for (ExpeditionWarTitan titan : titans) {
                        if(titan.getGid() == entry.getKey() && titan.isTitanIdle()) {
                            allSoldiers.put(titan.getGid(), 1);
                        }
                    }
                } else if (GlobalType.isFighter(entry.getKey())) {
                    if (fighterId != null) {
                        for (ExpeditionWarFighter fighter : fighters) {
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

        ExpeditionWarTroop troopInfo = new ExpeditionWarTroop(allSoldiers);
        troopInfo.setFighterId(fighterId);
        troopInfo.setUserId(userInfo.getId());
        troopInfo.setMarchSpeed(marchSpeed);
        troopInfo.setPower(power);
        troopInfo.setTroopPowerLimit(troopPowerLimit);
        troopInfo.setWarId(army.getWarId());
        if(itemGids != null && itemGids.size() > 0) {
        	troopInfo.setItemGids(itemGids);
        	LoggerService.debug("createItemTroop userId:{},troopId:{},itemGids:{}",userInfo.getId(),troopInfo.getId(),itemGids);
        }
        ExpeditionTroopService.instance.create(troopInfo);
        for(ExpeditionWarTitan titan : titans) {
        	if (titan != null && allSoldiers.containsKey(titan.getGid())) {
        		ExpeditionTitanService.instance.titanToBattle(titan, troopInfo.getId());
            }
        }
        if (fighterId != null) {
            ExpeditionWarFighter exFighter = ExpeditionFighterService.instance.getFighter(userInfo.getId(), fighterId);
            if (exFighter != null && allSoldiers.containsKey(exFighter.getGid())) {
                ExpeditionFighterService.instance.FighterToTroop(exFighter, troopInfo.getId());
            }
        }
        updateViewEWUserData(userInfo.getId());
        LoggerService.debug("troop {} use soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(allSoldiers), army.toString());
        LoggerService.logSoldiers(userInfo.getId(), allSoldiers, "use soldiers", String.valueOf(troopInfo.getId()), army.toString());
        return troopInfo;
    }

    public void addPuppets(ExpeditionUserInfo user, Map<Integer, Integer> puppets) {
        if (puppets == null) {
            return;
        }
        ExpeditionWarArmy army = getUserArmy(user.getId());
        if (army == null) {
            return;
        }
        army.addPuppets(puppets);
        ExpeditionArmyService.instance.update(army);
    }

    public void returnTroopSoldiers(ExpeditionWarTroop troopInfo) {
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(troopInfo.getSoldiers());
        Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);

        if (puppets != null && !puppets.isEmpty()) {
            addPuppets(user, puppets);
            LoggerService.logSoldiers(user.getId(), puppets, "return puppets", String.valueOf(troopInfo.getId()));
            LoggerService.debug("troop {} return puppets {}", troopInfo.getId(), JsonUtils.toString(puppets));
        }
        if (!soldiers.isEmpty()) {
            ExpeditionWarArmy army = getUserArmy(user.getId());
            if (army != null) {
                army.addSoldiers(soldiers);
                update(army);
                LoggerService.logSoldiers(user.getId(), soldiers, "return soldiers", String.valueOf(troopInfo.getId()), army.toString());
                LoggerService.debug("troop {} return soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(soldiers), army.toString());
            } else {
                ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(troopInfo.getWarId());
                if (war == null || !war.inFight()) {
                    LoggerService.error("returnTroopSoldiers failed! not in fight status and army is clear! war {} troop {} user {} return soldiers {} ",
                            troopInfo.getWarId(), troopInfo.getId(), troopInfo.getUserId(), soldiers);
                } else {
                    LoggerService.error("returnTroopSoldiers failed! can not find army! war {} troop {} user {} return soldiers {}", troopInfo.getWarId(),
                            troopInfo.getId(), troopInfo.getUserId(), soldiers);
                }
            }
        }
    }

    public int getUserPuppetPower(ExpeditionUserInfo user) {
        ExpeditionWarArmy army = getUserArmy(user.getId());
        return WarriorConfManager.getInstance().getWarriorPower(army.getPuppetMap());
    }

    public ViewEWUpdateUserData createViewEWUserData(long userId) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userId);
        ViewEWUpdateUserData view = new ViewEWUpdateUserData();
        if (Objects.nonNull(city) && Objects.nonNull(army)) {
            ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(army.getWarId());
            view.army = GameUtility.convertMapToIntList(army.getSoldierMap());
            view.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
            view.treatment = GameUtility.convertMapToIntList(army.getTreatmentMap());
            view.treatmentTime = army.getTimeLeft();
            view.puppet = GameUtility.convertMapToIntList(army.getPuppetMap());
            WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            view.maxHp = wu.getMaxHp();
            view.curHp = wu.getCurHp();
            view.itemBuffs = ExpeditionBuffService.instance.findBubbleBuffs(war.getId(), userId, wu.getAllianceId());
            view.attackBuffs = Lists.newArrayList();
            view.prepareSkill = ExpeditionService.instance.createExpeditionWarPrepareSkill(wu.getAllianceId(), war.getId());
            if (city.hasPet()) {
                view.petIdle = city.isPetIdle() ? 1 : 0;
            } else {
                view.petIdle = 0;
            }
            view.buffList = ExpeditionBaseNodeService.instance.getWarBuffList(war.getId(), userId);
            view.titanStates = ExpeditionTitanService.instance.getTitanState(userId);
            view.fighterStates = ExpeditionFighterService.instance.getFighterState(userId);
        }
        return view;
    }

    public void updateViewEWUserData(long userId) {
        RPCEWUpdateUserData.Response msg = new RPCEWUpdateUserData.Response();
        msg.userData = createViewEWUserData(userId);
        msg.userId = userId;
        msg.success = true;
        WorldExpeditionMessageManager.instance.sendToUser(userId, msg);
    }

    public ExpeditionWarArmy enterMap(ViewEWEnterData enterData) {
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(enterData.userId);
        if (army == null) {
            army = new ExpeditionWarArmy();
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
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userId);
        if (army == null) {
            return new HashMap<Integer, Integer>();
        }
        return army.getPuppetMap();
    }

}