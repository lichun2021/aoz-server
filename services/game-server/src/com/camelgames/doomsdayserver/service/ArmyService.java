package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SpaceWarHospital;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class ArmyService {
    public static ArmyService instance;
    private GameStorageManager storageManager;

    public ArmyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public Army createUserArmy(long uid) {
        Army army = new Army();
        army.setUserId(uid);
        army.setZombieHospitalReset(1);
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>();
        for (Reward reward : GlobalConf.instance.getInitSolider()) {
            soldiers.put(reward.getId(), reward.getCount());
        }
        army.addSoldiers(soldiers);

        Map<Integer, Integer> woundSoldiers = new HashMap<Integer, Integer>();
        for (Reward reward : GlobalConf.instance.getInitWoundSoldier()) {
            woundSoldiers.put(reward.getId(), reward.getCount());
        }
        army.addWoundeds(woundSoldiers);
        storageManager.create(army);
        return army;
    }

    public void update(Army army) {
        storageManager.update(army);
        CommonResponse.get(army.getUserId()).getMessage().getUpdate().army = ViewService.instance.createArmyViewById(army.getUserId());
    }

    public void delete(Army army) {
        storageManager.delete(army);
    }

    public void create(Army army) {
        storageManager.create(army);
    }

    private Army getArmy(long uid) {
        MapNodeManager.getInstance().lockUser(uid);
        Army army = storageManager.getCross(Army.class, uid);
        if (army == null) {
            army = createUserArmy(uid);
        }
        return army;
    }
    
    private Army getArmyRead(long uid) {
        Army army = storageManager.getCross(Army.class, uid);
        return army;
    }

    public Map<Integer, Integer> getUserArmySoldiers(long userId) {
        Army army = ArmyService.instance.getUserArmy(userId);
        return army.getSoldierMap();
    }
    
    public Map<Integer, Integer> getUserArmySoldiersWithoutZombie(long userId) {
        Map<Integer, Integer> map = Maps.newHashMap();
        Army army = ArmyService.instance.getUserArmy(userId);
        for(Entry<Integer, Integer> entry : army.getSoldierMap().entrySet()){
            if(!GlobalType.isZombieSolider(entry.getKey())){
                map.put(entry.getKey(), entry.getValue());
            }
        }
        return map;
    }

    public Map<Integer, Integer> getUserArmyWoundeds(long userId) {
        Army army = ArmyService.instance.getUserArmy(userId);
        return army.getWoundedMap();
    }

    /**
     * 城内存活的兵力(空闲部队+后勤中心)
     */
    public Map<Integer, Integer> getUserArmyAlive(long userId) {
        Army army = getUserArmy(userId);
        Map<Integer, Integer> totalMap = Maps.newHashMap();
        army.getSoldierMap().forEach((gid, num) -> {
            totalMap.merge(gid, num, Integer::sum);
        });
        army.getWoundedMap().forEach((gid, num) -> {
            totalMap.merge(gid, num, Integer::sum);
        });
        ZombiePetHospital zombiePetHospital = ZombiePetService.instance.getZombiePetHospital(userId);
        if(zombiePetHospital != null) {
        	Map<Integer, Integer> zombieWounded = zombiePetHospital.getWoundedMap();
        	if(!zombieWounded.isEmpty()) {
        		zombieWounded.forEach((gid, num) -> {
                    totalMap.merge(gid, num, Integer::sum);
                });
        	}
        }
        return totalMap;
    }
    
    public Map<Integer, Integer> getUserArmyWoundedsRead(long userId) {
        Army army = ArmyService.instance.getUserArmyRead(userId);
        return army.getWoundedMap();
    }
    

    public Army getUserArmy(long userId) {
        return getArmy(userId);
    }
    
    public Army getUserArmyRead(long userId) {
        return getArmyRead(userId);
    }

    /**
     * 检查可用士兵 gid & count
     *
     * @param user , Map{gid,count}
     * @return true 合法
     */
    public boolean checkSoldierGidAndCount(UserInfo user, Map<Integer, Integer> map) {
        boolean retBool = false;
        Army army = getUserArmy(user.getId());
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            retBool = army.enoughSoldierCount(ent.getKey(), ent.getValue());
            if (!retBool) {
                return false;
            }
        }
        return retBool;
    }
    
    public void checkRecruitSoldier(UserInfo user, Map<Integer, Integer> newSoldierMap) {
        checkRecruitSoldier(user, newSoldierMap, null);
    }
    
    /**
     * 是否可以继续招募新的士兵
     * @param user
     * @param newSoldierMap
     * @param logList 用于测试打印log
     */
    public void checkRecruitSoldier(UserInfo user, Map<Integer, Integer> newSoldierMap, List<String> logList) {
        Map<Integer, Integer> totalSoldierMap = totalSoldier(user, logList);
        Map<Integer, Integer> logTotalMap = filterZombies(totalSoldierMap);
        Map<Integer, Integer> checkSoldierMap = GameUtility.merge(totalSoldierMap, newSoldierMap);
        Map<Integer, Integer> filter = filterZombies(checkSoldierMap);
        int logPopulation = WarriorConfManager.getInstance().getWarriorPopulation(logTotalMap);
        int newPopulation = WarriorConfManager.getInstance().getWarriorPopulation(filter);
        if (logList != null) {
            logList.add("#过滤丧尸兵后:" + GameUtility.convertIntMapToStr(logTotalMap));
            logList.add("#过滤丧尸兵后的总单位数:" + logPopulation);
            logList.add("#本次新招募的士兵:" + GameUtility.convertIntMapToStr(newSoldierMap));
            logList.add("#新旧合并:" + GameUtility.convertIntMapToStr(checkSoldierMap));
            logList.add("#新旧合并过滤丧尸兵:" + GameUtility.convertIntMapToStr(filter));
            logList.add("#新的总单位数:" + newPopulation);
        }
        if (logList == null) {
            Assertion.isTrue(newPopulation <= GlobalConf.instance.getArmyLimit(), RPCErrorType.ErrorTotalSoldierLimit,
                    "user %d recruit soldier limit. RecruitSoldier %s, NewPopulation %d, oldPopulation %d, new soldier: %s, old soldier: %s", user.getId(), GameUtility.convertIntMapToStr(newSoldierMap), newPopulation, logPopulation, GameUtility.convertIntMapToStr(filter), GameUtility.convertIntMapToStr(logTotalMap));
        }
    }
    
    public Map<Integer, Integer> filterZombies(Map<Integer, Integer> soldierMap) {
        Map<Integer, Integer> filter = Maps.newHashMap();
        for (Entry<Integer, Integer> soldier : soldierMap.entrySet()) {
            int gid = soldier.getKey();
            if(!GlobalType.isZombieSolider(gid)){
                filter.put(soldier.getKey(), soldier.getValue());
            }
        }
        return filter;
    }

    /**
     * 玩家所有的兵(需要去掉飞行单位、泰坦、丧尸兵)
     * 镜像: 巅峰\秘镜\远征\蛮荒
     */
    public Map<Integer, Integer> totalSoldier(UserInfo user, List<String> logList) {
        long total = 0;
        Map<Integer, Integer> totalSoldier = Maps.newHashMap();
        // 城内空闲部队 后勤中心伤兵
        Map<Integer, Integer> userArmyAlive = ArmyService.instance.getUserArmyAlive(user.getId());
        if (!userArmyAlive.isEmpty()) {
            totalSoldier = GameUtility.merge(totalSoldier, userArmyAlive);
            if (logList != null) {
                logList.add(user.getId() + ". 1城内空闲部队&后勤中心伤兵>" + GameUtility.convertIntMapToStr(userArmyAlive));
            }
        }
        // 生化医院伤兵
        //ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
        //if (hospital != null) {
        //    totalSoldier = GameUtility.merge(totalSoldier, hospital.getWoundedMap());
        //}
        // 时空医院伤兵
        SpaceWarHospital swHospital = SpaceWarService.instance.getSWHospital(user.getId());
        if (swHospital != null && swHospital.isValid()) {
            totalSoldier = GameUtility.merge(totalSoldier, swHospital.getDeadMap());
            if (logList != null) {
                logList.add(user.getId() + ". 2时空医院伤兵>" + GameUtility.convertIntMapToStr(swHospital.getDeadMap()));
            }
        }
        // 城外部队
        List<TroopInfo> troopInfoList = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfoList) {
            totalSoldier = GameUtility.merge(totalSoldier, troopInfo.getSoldiers());
            if (logList != null) {
                logList.add(user.getId() + ". 3城外部队>" + GameUtility.convertIntMapToStr(troopInfo.getSoldiers()));
            }
        }
        // 正在招募的兵  晋升部队
        List<Building> buildings = CityService.instance.getBuildings(user.getId());
        for (Building building : buildings) {
            if (building.getTimeLeft() <= 0) {
                continue;
            }
            if (GlobalType.isBarracks(building.getGid()) || building.getGid() == GlobalType.cityDrillField.id()) {
                totalSoldier = GameUtility.merge(totalSoldier, GameUtility.convertIntListToMap(building.getProductionData()));
                if (logList != null) {
                    logList.add(user.getId() + ". 4正在招募的兵&晋升部队>" + GameUtility.convertListToString(building.getProductionData()));
                }
            }
        }
        // 联盟急救中心
        Map<Integer, Integer> undead = UserUndeadSoldierService.instance.getUserUndeadSoldierMap(user.getId());
        if (!undead.isEmpty()) {
            totalSoldier = GameUtility.merge(totalSoldier, undead);
            if (logList != null) {
                logList.add(user.getId() + ". 5联盟急救中心>" + GameUtility.convertIntMapToStr(undead));
            }
        }
        // 跨服激战医院
        List<UserSlaughterCarnivalActivity> infos = SlaughterCarnivalActivityService.instance.findUserSlaughterList(user.getId());
        for (UserSlaughterCarnivalActivity userSlaughterCarnivalActivity : infos) {
            totalSoldier = GameUtility.merge(totalSoldier, Maps.newHashMap(userSlaughterCarnivalActivity.getWoundMap()));
            if (logList != null) {
                logList.add(user.getId() + ". 6跨服激战医院>" + GameUtility.convertIntMapToStr(Maps.newHashMap(userSlaughterCarnivalActivity.getWoundMap())));
            }
        }
        // 大循环
        List<SuperCarnivalWarHospital> superCarnivalHospitals = SuperCarnivalHospitalService.instance.findHospitalList(user.getId());
        for (SuperCarnivalWarHospital superCarnivalWarHospital : superCarnivalHospitals) {
            totalSoldier = GameUtility.merge(totalSoldier, Maps.newHashMap(superCarnivalWarHospital.getWoundMap()));
            if (logList != null) {
                logList.add(user.getId() + ". 7大循环>" + GameUtility.convertIntMapToStr(Maps.newHashMap(superCarnivalWarHospital.getWoundMap())));
            }
        }
        return totalSoldier;
    }

    public void addSoldiers(UserInfo user, Map<Integer, Integer> map, String logName) {
        if (map == null) {
            return;
        }
        Army army = getUserArmy(user.getId());
        LoggerService.debug("ArmyServcie addSoldiers start {}, user={}, logName={}", army.getSoldierMap(), user.getId(), logName);
        army.addSoldiers(map);
        LoggerService.debug("ArmyServcie addSoldiers end {}, user={}, logName={} ", army.getSoldierMap(), user.getId(), logName);
        update(army);
        LoggerService.logSoldiers(logName, user.getId(), map, "add_soldier", army.toString());
    }

    private void removeSoldiers(UserInfo user, Map<Integer, Integer> map) {
        Army army = getUserArmy(user.getId());
        army.removeSoldiers(map);
        update(army);
    }

    public double getUserArmyFightPower(UserInfo user) {
        Army army = getUserArmy(user.getId());
        return WarriorConfManager.getInstance().getDoubleWarriorPower(army.getSoldierMap());
    }

    public void addWoundedSoldiers(UserInfo user, Map<Integer, Integer> map) {
        Army army = getUserArmy(user.getId());
        army.addWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "add_wounded", army.toString());
    }

    public void cureWoundedSoldiers(UserInfo user, Map<Integer, Integer> map) {

        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(map);
        Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);
        ArmyService.instance.addSoldiers(user, soldiers, "hospitalHarvest");
        ArmyService.instance.addPuppets(user, puppets);
        ArmyService.instance.removeWoundedSoldiers(user, map);

    }

    public void removeWoundedSoldiers(UserInfo user, Map<Integer, Integer> map) {
        // 解雇伤兵时，医院必须处于idle状态
        Building build = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());
        if (build == null || build.getStatus() != BuildingStatus.idle) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        Army army = getUserArmy(user.getId());
        army.removeWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "remove_wounded", army.toString());
    }
    
    //生化医院洗数据时候调用
    public void forceRemoveWoundedSoldiers(UserInfo user, Map<Integer, Integer> map) {
        Army army = getUserArmy(user.getId());
        army.removeWoundeds(map);
        this.update(army);
        LoggerService.logSoldiers(user.getId(), map, "remove_wounded", army.toString());
    }

    public TroopInfo createTroop(UserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, MarchType marchType) {
        Map<Integer, Integer> allSoldiers = new HashMap<Integer, Integer>();
        List<Titan> titans = TitanService.instance.getTitans(userInfo.getId());
        List<Fighter> fighters = FighterService.instance.getActiveFighters(userInfo.getId());
        if (soldiers != null) {
            removeSoldiers(userInfo, soldiers);
            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
                if (GlobalType.isTitan(entry.getKey())) {
                    for (Titan titan : titans) {
                        if(titan.getGid() == entry.getKey() && titan.isIdle()) {
                            allSoldiers.put(titan.getGid(), 1);
                        }
                    }
                } else if (GlobalType.isFighter(entry.getKey())) {
                    if (fighterId != null) {
                        for (Fighter fighter : fighters) {
                            if (fighter.getGid() == entry.getKey() && fighter.getId() == fighterId && fighter.isIdle()) {
                                allSoldiers.put(fighter.getGid(), 1);
                            }
                        }
                    }
                } else {
                    allSoldiers.put(entry.getKey(), entry.getValue());
				}
            }
        }

        TroopInfo troopInfo = new TroopInfo(allSoldiers);
        troopInfo.setUserId(userInfo.getId());
        troopInfo.setPreSoldierPower(WarriorConfManager.getInstance().getWarriorPower(allSoldiers, userInfo.getId(), fighterId));
        SuperCarnivalWar superCarnivalWar = SuperCarnivalService.instance.getCurrentWar();
        if (superCarnivalWar != null && superCarnivalWar.isFight()) {
            troopInfo.setCrossCarnivalId(superCarnivalWar.getId());
            // 排除部队协防的情况
//            if (marchType != null && marchType == MarchType.reinforce) {
//                troopInfo.setCrossCarnivalId(0l);
//            }
        }

        if (fighterId != null) {
            troopInfo.setFighterId(fighterId);
        }
        TroopService.instance.create(troopInfo);
       
        Army army = getUserArmy(userInfo.getId());
        LoggerService.debug("troop {} use soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(allSoldiers), army.toString());
        LoggerService.logSoldiers(userInfo.getId(), allSoldiers, "use soldiers", String.valueOf(troopInfo.getId()), army.toString());
        return troopInfo;
    }

    public void addPuppets(UserInfo user, Map<Integer, Integer> puppets) {
        if (puppets == null) {
            return;
        }
        WallInfo wall = WallService.instance.getWallInfo(user);
        wall.addPuppets(puppets);
        WallService.instance.update(wall);
    }

    public void returnTroopSoldiers(TroopInfo troopInfo) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>(troopInfo.getSoldiers());
        Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);

        if (puppets != null && !puppets.isEmpty()) {
            addPuppets(user, puppets);
            LoggerService.logSoldiers(user.getId(), puppets, "return puppets", String.valueOf(troopInfo.getId()));
            LoggerService.debug("troop {} return puppets {}", troopInfo.getId(), JsonUtils.toString(puppets));
        }
        if (!soldiers.isEmpty()) {
            Army army = getUserArmy(user.getId());
            army.addSoldiers(soldiers);
            update(army);
            LoggerService.logSoldiers(user.getId(), soldiers, "return soldiers", String.valueOf(troopInfo.getId()), army.toString());
            LoggerService.debug("troop {} return soldiers {} army {}", troopInfo.getId(), JsonUtils.toString(soldiers), army.toString());
        }
    }

    public void fireSoldiers(UserInfo user, Map<Integer, Integer> soldiers) {
        int puppetSize = soldiers.containsKey(GlobalType.warriorPupplet.id()) ? soldiers.get(GlobalType.warriorPupplet.id()) : 0;
        if (puppetSize > 0) {
            WallInfo wall = WallService.instance.getWallInfo(user);
            wall.removePuppet(GlobalType.warriorPupplet.id(), puppetSize);
            WallService.instance.update(wall);
        }

        soldiers.remove(GlobalType.warriorPupplet.id());
        if (soldiers.size() > 0) {
            removeSoldiers(user, soldiers);
        }

        LoggerService.logSoldiers(user.getId(), soldiers, "fire_soldier");

    }

    public int getUserPuppetPower(UserInfo user) {
        WallInfo wall = WallService.instance.getWallInfo(user);
        return WarriorConfManager.getInstance().getWarriorPower(wall.getPuppetMap());
    }

    public void harvestPuppets(UserInfo user, Map<Integer, Integer> puppets) {
        if (puppets != null) {
            // 判断最大值
            int currentSize = getPuppetLeftNum(user);

            Map<Integer, Integer> newPuppets = Maps.newHashMap();
            for (Entry<Integer, Integer> ent : puppets.entrySet()) {
                if (currentSize <= 0)
                    continue;
                if (currentSize >= ent.getValue()) {
                    newPuppets.put(ent.getKey(), ent.getValue());
                    currentSize -= ent.getValue();
                } else {
                    newPuppets.put(ent.getKey(), currentSize);
                    currentSize = 0;
                }
            }
            ArmyService.instance.addPuppets(user, newPuppets);
            RandomTaskService.instance.recordRecruitSolider(user.getId(), newPuppets);
            LoggerService.logSoldiers(user.getId(), newPuppets, "add_puppet");
            
            int addPuppetNum = 0;
            for (int v : newPuppets.values()) {
                addPuppetNum += v;
            }
//            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.RecruitPuppet, addPuppetNum);
        }
    }

    public int getPuppetNum(UserInfo user) {
        Map<Integer, Integer> wall = WallService.instance.getWallPuppet(user);
        int curPuppet = 0;
        for (int v : wall.values()) {
            curPuppet += v;
        }

        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troop : troops) {
            if (troop.getSoldiers().containsKey(GlobalType.warriorPupplet.id())) {
                curPuppet += troop.getSoldiers().get(GlobalType.warriorPupplet.id());
            }
        }

        Army army = ArmyService.instance.getArmy(user.getId());
        for (Entry<Integer, Integer> ent : army.getWoundedMap().entrySet()) {
            if (ent.getKey() == GlobalType.warriorPupplet.id()) {
                curPuppet += ent.getValue();
            }
        }
        return curPuppet;
    }

    public List<Integer> getMaxSoldiers(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<Integer> retList = new ArrayList<Integer>();
        int total = TroopService.instance.getTroopSoliderCountLimit(user);
        Army army = ArmyService.instance.getArmy(user.getId());
        TreeMap<Integer, Integer> solMap = new TreeMap(army.getSoldierMap());
        List<Integer> warriorOrders = WarriorConfManager.getInstance().getWarriorOrder();
        for (int index = 0; index < warriorOrders.size(); index++) {
            int gid = warriorOrders.get(index);
            Integer count = solMap.get(gid);
            if (count == null) {
                continue;
            }
            int addCount = total > count ? count : total;
            retList.add(gid);
            retList.add(addCount);
            total = total - addCount;
            if (total == 0) {
                break;
            }

        }
        return retList;
    }

    public int getPuppetLeftNum(UserInfo user) {
        return GlobalConf.instance.getRecruitWarriorBaseCount() + CityService.instance.getUserEffectValue(user, TechEffectType.puppetLimit) - getPuppetNum(user);
    }

    public void processLogin(UserInfo user) {
        // 检查army中是否有傀儡,如果有傀儡,放到wall里面
        Army army = this.getUserArmy(user.getId());
        if (army != null) {
            Integer puppeltNum = army.getSoldierMap().get(GlobalType.warriorPupplet.id());
            if (puppeltNum != null && puppeltNum > 0) {
                Map<Integer, Integer> puppletMap = Maps.newHashMap();
                puppletMap.put(GlobalType.warriorPupplet.id(), puppeltNum);
                army.removeSoldiers(puppletMap);
                this.update(army);

                harvestPuppets(user, puppletMap);
            }
        }
    }
    
    /**
     * 参加蛮荒,跑马,新远征,巅峰,秘境时,激战医院中的兵自动带入战场
     */
    public List<Integer> getSpecialWarSolider(UserInfo user, boolean puppet) {
        Map<Integer, Integer> allSoliderMap = ArmyService.instance.getUserArmySoldiers(user.getId());
//        allSoliderMap = GameUtility.add(allSoliderMap, WallService.instance.getWallPuppet(user));
        List<UserSlaughterCarnivalActivity> infos = SlaughterCarnivalActivityService.instance.findUserSlaughterList(user.getId());
        for (UserSlaughterCarnivalActivity info : infos) {
            allSoliderMap = GameUtility.add(allSoliderMap, Maps.newHashMap(info.getWoundMap()));
        }
//        List<SuperCarnivalWarHospital> superCarnivalHospitals = SuperCarnivalHospitalService.instance.findHospitalList(user.getId());
//        for (SuperCarnivalWarHospital info : superCarnivalHospitals) {
//            allSoliderMap = GameUtility.add(allSoliderMap, Maps.newHashMap(info.getWoundMap()));
//        }
        Map<Integer, Integer> ret = Maps.newHashMap();
        for (Entry<Integer, Integer> ent : allSoliderMap.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }
            if (puppet) {
                if (GlobalType.warriorPupplet.id() == ent.getKey()) {
                    ret.put(ent.getKey(), ent.getValue());
                }
            } else {
                if (GlobalType.warriorPupplet.id() != ent.getKey()) {
                    ret.put(ent.getKey(), ent.getValue());
                }
            }
        }

        return GameUtility.convertMapToIntList(ret);
    }

    public void logSolidersDebug(UserInfo user, String logName) {
        Army army = ArmyService.instance.getArmy(user.getId());

        Map<Integer, Integer> allmap = Maps.newHashMap();
        allmap = GameUtility.add(allmap, Maps.newHashMap(army.getWoundedMap()));
        allmap = GameUtility.add(allmap, Maps.newHashMap(army.getSoldierMap()));
        List<TroopInfo> troopInfos = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfos) {
            allmap = GameUtility.add(allmap, Maps.newHashMap(troopInfo.getSoldiers()));
        }
        List<UserSlaughterCarnivalActivity> infos = SlaughterCarnivalActivityService.instance.findUserSlaughterList(user.getId());
        for (UserSlaughterCarnivalActivity info : infos) {
            allmap = GameUtility.add(allmap, Maps.newHashMap(info.getWoundMap()));
        }
        List<SuperCarnivalWarHospital> superCarnivalHospitals = SuperCarnivalHospitalService.instance.findHospitalList(user.getId());
        for (SuperCarnivalWarHospital info : superCarnivalHospitals) {
            allmap = GameUtility.add(allmap, Maps.newHashMap(info.getWoundMap()));
        }
        LoggerService.debug("logSolidersDebug {} - {} - {} ", logName, user.getId(), GameUtility.parseTypeCountMapToString(allmap));
    }

    /**
     * 挖矿可派出的所有士兵
     */
    public Map<Integer, Integer> getMineWarSolider(UserInfo user) {
        Army army = storageManager.getCross(Army.class, user.getId());
        if (army == null) {
            return new HashMap<Integer, Integer>();
        }
        Map<Integer, Integer> allSoliderMap = army.getSoldierMap();
        List<TroopInfo> troopInfos = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfos) {
            allSoliderMap = GameUtility.add(allSoliderMap, Maps.newHashMap(troopInfo.getSoldiers()));
        }
        List<UserSlaughterCarnivalActivity> infos = SlaughterCarnivalActivityService.instance.findUserSlaughterList(user.getId());
        for (UserSlaughterCarnivalActivity info : infos) {
            allSoliderMap = GameUtility.add(allSoliderMap, Maps.newHashMap(info.getWoundMap()));
        }

        List<SuperCarnivalWarHospital> superCarnivalHospitals = SuperCarnivalHospitalService.instance.findHospitalList(user.getId());
        for (SuperCarnivalWarHospital info : superCarnivalHospitals) {
            allSoliderMap = GameUtility.add(allSoliderMap, Maps.newHashMap(info.getWoundMap()));
        }

        Map<Integer, Integer> ret = Maps.newHashMap();
        for (Entry<Integer, Integer> ent : allSoliderMap.entrySet()) {
            if (GlobalType.warriorPupplet.id() != ent.getKey()) {
                ret.put(ent.getKey(), ent.getValue());
            }
        }

        //添加泰坦作为玩家拥有兵种检查派兵类型
        List<Titan> userTitans = TitanService.instance.getTitans(user.getId());
        for (Titan titan : userTitans) {
            ret.put(titan.getGid(), 1);
        }
        List<Fighter> userFighters = FighterService.instance.getFighters(user.getId());
        for (Fighter userFighter : userFighters) {
            ret.put(userFighter.getGid(), 1);
        }
        return ret;
    }

    public Boolean checkMineSoliders(UserInfo user, Map<Integer, Integer> soldierMap) {
        Map<Integer, Integer> allSoliders = getMineWarSolider(user);

        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            if (!allSoliders.containsKey(entry.getKey())) {
                LoggerService.debug("checkMineSoldiers uid:{} not has {} soldier", user.getId(), entry.getKey());
                return false;
            }
            if (allSoliders.get(entry.getKey()) < entry.getValue()) {
                LoggerService.debug("checkMineSoldiers uid:{} not has soldier: actual num:{}, upload soldier {}", user.getId(),
                        allSoliders.get(entry.getKey()), entry.getValue());
                return false;
            }
        }
        return true;
    }

}