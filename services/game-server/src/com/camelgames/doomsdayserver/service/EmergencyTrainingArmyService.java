package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingArmy;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingEffect;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingTitan;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingWarplane;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TrailTitanConf;
import com.camelgames.doomsdayserver.configs.TrailWarplaneConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class EmergencyTrainingArmyService {
    public static EmergencyTrainingArmyService instance;
    private GameStorageManager storageManager;

    public EmergencyTrainingArmyService() {
        instance = this;
    }

    public void processLogin(UserInfo user) {

    }

    public void onBootstrap() {

    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserEmergencyTrainingArmy army) {
        this.storageManager.create(army);
    }

    public void update(UserEmergencyTrainingArmy army) {
        this.storageManager.update(army);
    }

    public List<UserEmergencyTrainingArmy> findArmies(long userId) {
        return this.storageManager.query(UserEmergencyTrainingArmy.class, userId);
    }

    public UserEmergencyTrainingArmy findArmy(long userId, long activityId) {
        List<UserEmergencyTrainingArmy> armies = findArmies(userId);
        return armies.stream().filter(a -> a.getActivityId() == activityId).findAny().orElse(null);
    }

    public UserEmergencyTrainingArmy getOrCreateArmy(long userId, long activityId) {
        UserEmergencyTrainingArmy army = findArmy(userId, activityId);
        if (army == null) {
            army = new UserEmergencyTrainingArmy(userId, activityId);
            initArmy(army);
            this.create(army);
        }
        return army;
    }

    private void initArmy(UserEmergencyTrainingArmy army) {
        EmergencyTrainingActivityConf conf = EmergencyTrainingActivityManager.instance.getConfById(army.getActivityId());
        army.addSoldiers(conf.getInitSoldier());
    }

    public void create(UserEmergencyTrainingTitan titan) {
        this.storageManager.create(titan);
    }

    public void update(UserEmergencyTrainingTitan titan) {
        this.storageManager.update(titan);
    }

    public List<UserEmergencyTrainingTitan> findTitans(long userId) {
        return this.storageManager.query(UserEmergencyTrainingTitan.class, userId);
    }

    public List<UserEmergencyTrainingTitan> findTitans(long userId, long activityId) {
        List<UserEmergencyTrainingTitan> titans = findTitans(userId);
        return titans.stream().filter(t -> t.getActivityId() == activityId).collect(Collectors.toList());
    }

    public UserEmergencyTrainingTitan findTitan(long userId, long activityId, int type) {
        List<UserEmergencyTrainingTitan> titans = findTitans(userId, activityId);
        return titans.stream().filter(t -> t.getTitanType() == type).findAny().orElse(null);
    }

    public UserEmergencyTrainingTitan getOrCreateTitan(long userId, long activityId, int type) {
        UserEmergencyTrainingTitan titan = findTitan(userId, activityId, type);
        if (titan == null) {
            titan = new UserEmergencyTrainingTitan(userId, activityId, type);
            this.create(titan);
        }
        return titan;
    }

    public void create(UserEmergencyTrainingWarplane warplane) {
        this.storageManager.create(warplane);
    }

    public void update(UserEmergencyTrainingWarplane warplane) {
        this.storageManager.update(warplane);
    }

    public List<UserEmergencyTrainingWarplane> findWarplanes(long userId) {
        return this.storageManager.query(UserEmergencyTrainingWarplane.class, userId);
    }

    public UserEmergencyTrainingWarplane findWarplane(long userId, long activityId) {
        List<UserEmergencyTrainingWarplane> warplanes = findWarplanes(userId);
        return warplanes.stream().filter(w -> w.getActivityId() == activityId).findAny().orElse(null);
    }

    public UserEmergencyTrainingWarplane getOrCreateWarplane(long userId, long activityId) {
        UserEmergencyTrainingWarplane warplane = findWarplane(userId, activityId);
        if (warplane == null) {
            warplane = new UserEmergencyTrainingWarplane(userId, activityId);
            this.create(warplane);
        }
        return warplane;
    }

    public void create(UserEmergencyTrainingEffect effect) {
        this.storageManager.create(effect);
    }

    public void update(UserEmergencyTrainingEffect effect) {
        this.storageManager.update(effect);
    }

    public List<UserEmergencyTrainingEffect> findEffects(long userId) {
        return this.storageManager.query(UserEmergencyTrainingEffect.class, userId);
    }

    public UserEmergencyTrainingEffect findEffect(long userId, long activityId) {
        List<UserEmergencyTrainingEffect> effects = findEffects(userId);
        return effects.stream().filter(e -> e.getActivityId() == activityId).findAny().orElse(null);
    }

    public UserEmergencyTrainingEffect getOrCreateEffect(long userId, long activityId) {
        UserEmergencyTrainingEffect effect = findEffect(userId, activityId);
        if (effect == null) {
            effect = new UserEmergencyTrainingEffect(userId, activityId);
            this.create(effect);
        }
        return effect;
    }

    public BattleTroopData createUserTroop(long userId, long activityId) {
        ViewUserSimple userView = createUserView(userId);
        UserEmergencyTrainingArmy army = findArmy(userId, activityId);
        Map<Integer, Integer> soldierMap = Maps.newHashMap(army.getSoldierMap());
        int soldierPop = calcPopulation(soldierMap);
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        Assertion.notNull(activityConf, "user %d et activity id %d error.", userId, activityId);
        boolean havaEnoughSoldier = (double) soldierPop / (calcPopulation(army.getWoundedMap()) + soldierPop) > (activityConf.getBattleLimit() / 1000.0d);
        List<UserEmergencyTrainingTitan> titans = havaEnoughSoldier ? findTitans(userId, activityId) : Lists.newArrayList();
        Map<Integer, List<Integer>> titanBattleInfo = new HashMap<>();
        Map<Integer, Integer> battleTech = new HashMap<>();
        UserEmergencyTrainingEffect effect = findEffect(userId, activityId);
        if (effect != null) {
            battleTech = GameUtility.add(battleTech, GameUtility.convertIntListToMap(effect.getTemporary()));
            battleTech = GameUtility.add(battleTech, GameUtility.convertIntListToMap(effect.getPermanent()));
            battleTech = GameUtility.add(battleTech, HeroService.instance.getFinalSkillEffectMap(GameUtility.convertIntListToMap(effect.getHeroSkill())));
        }
        for (UserEmergencyTrainingTitan titan : titans) {
            TrailTitanConf conf = ConfigManager.getInstance().getTrailTitanConf(titan.getTitanType(), titan.getConfigGid());
            if (conf != null) {
                soldierMap.put(conf.getGid(), 1);
                titanBattleInfo.put(conf.getTypeId(), TitanService.instance.getTitanBattleInfo(conf.getTypeId(), conf.getStage() - 1, conf.getSkillLevel() - 1, conf.getEquipSkillLevel() - 1));
                battleTech = GameUtility.add(battleTech, TitanService.instance.getTitanEffect(conf.getTypeId(), conf.getStage() - 1, conf.getSkillLevel() - 1, conf.getEquipPartLevel() - 1));
            }
        }
        List<Integer> fighterBattleInfo = new ArrayList<>();
        Integer fighterAdvanceLevel = null;
        UserEmergencyTrainingWarplane warplane = havaEnoughSoldier ? findWarplane(userId, activityId) : null;
        if (warplane != null) {
            TrailWarplaneConf conf = ConfigManager.getInstance().getTrailWarplaneConf(warplane.getConfigGid());
            if (conf != null) {
                soldierMap.put(conf.getGid(), 1);
                fighterBattleInfo = FighterService.instance.getFighterSkillEffect(conf.getStage() - 1, conf.getSkillLevel() - 1);
                fighterAdvanceLevel = Math.min((conf.getStage() - 1) / 10, 7);
                battleTech = GameUtility.add(battleTech, FighterService.instance.getFighterEffects(conf.getGid(), conf.getStage() - 1, conf.getSkillLevel() - 1));
            }
        }
        TroopFormation formation = new TroopFormation(userId, soldierMap);
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = userId;
        troopData.userId = userId;
        troopData.armyId = - 1;
        troopData.arriveTime = 0;
        troopData.arriveFrame = 0;
        troopData.userView = userView;
        troopData.armySourceId = troopData.userView.armySourceId;
        userView.titanBattleInfo = GameUtility.convertTitanBattleInfoToList(titanBattleInfo);
        userView.fighterBattleInfo = fighterBattleInfo;
        if (fighterAdvanceLevel != null) {
            userView.fighterAdvanceLevel = fighterAdvanceLevel;
        }
        userView.battleTechs = GameUtility.convertMapToIntList(TechEffectType.convertGlobalEffects(battleTech));
        formation.buildData(troopData, BattleFieldPosition.bottom);
        return troopData;
    }

    private int calcPopulation(Map<Integer, Integer> soldiers) {
        int population = 0;
        for (Entry<Integer, Integer> wounded : soldiers.entrySet()) {
            if (GlobalType.isTitan(wounded.getKey()) || GlobalType.isFighter(wounded.getKey())) {

            }
            population += wounded.getValue() * WarriorConfManager.getInstance().getWarriorConf(wounded.getKey()).getPopulation();
        }
        return population;
    }

    public ViewUserSimple createUserView(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        ViewUserSimple userView = new ViewUserSimple();
        userView.id = user.getId();
        userView.icon = user.getSystemIcon();
        userView.customIcon = user.getCustomIcon();
        userView.level = user.getLevel();
        userView.cityLevel = user.getCityLevel();
        userView.name = user.getName();
        if (user.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            userView.allianceShortName = alliance.getShortName();
        }
        userView.armySourceId = user.getBattleArmySourceId();
        userView.x = MapNode.idToX(user.getCityNodeId());
        userView.y = MapNode.idToY(user.getCityNodeId());
        return userView;
    }

    public List<Integer> reduceSoldier(long userId, long activityId, int popCount) {
        UserEmergencyTrainingArmy army = findArmy(userId, activityId);
        Map<Integer, Integer> soldierMap = new HashMap<>(army.getSoldierMap());
        Map<Integer, Integer> soldiers = Maps.newHashMap();
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            fac.add(entry.getKey(), 10);
        }
        int interval = 100;
        while (popCount > 0 && ! soldierMap.isEmpty()) {
            if (popCount < interval) {
                interval = popCount;
            }
            popCount -= interval;
            int gid = fac.get();
            int newCount = (int) ((float) interval) / WarriorConfManager.getInstance().getWarriorConf(gid).getPopulation();
            int leftCount = soldierMap.get(gid);
            if (leftCount >= newCount) {
                soldierMap.put(gid, leftCount - newCount);
            } else {
                newCount = leftCount;
                soldierMap.remove(gid);
                if (! soldierMap.isEmpty()) {
                    fac = new RandomElementFactory<Integer>();
                    for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
                        fac.add(entry.getKey(), 10);
                    }
                }
            }
            soldiers.put(gid, soldiers.getOrDefault(gid, 0) + newCount);
        }
        army.removeSoldiers(soldiers);
        army.addWoundeds(soldiers);
        update(army);
        Map<Integer, Integer> negatedSoldier = new HashMap<>(soldiers);
        negatedSoldier.replaceAll((k, v) -> - v);
        return GameUtility.convertMapToIntList(negatedSoldier);
    }

    public List<Integer> addSoldier(long userId, long activityId, int popCount) {
        return addSoldier(userId, activityId, 0, popCount);
    }

    /**
     * 兵力扩编
     *
     * @param index    1: 前排, 2: 中排, 3: 后排
     * @param popCount 增加总兵力人口数
     */
    public List<Integer> addSoldier(long userId, long activityId, int index, int popCount) {
        UserEmergencyTrainingArmy army = findArmy(userId, activityId);
        Map<Integer, Integer> soldierMap = Maps.newHashMap(army.getSoldierMap());
        if (soldierMap.isEmpty()) {
            EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
            soldierMap.putAll(activityConf.getInitSoldier());
        }
        Map<Integer, Integer> soldiers = Maps.newHashMap();
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            if (index > 0) {
                WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(entry.getKey());
                if (warriorConf.getBattleRow() != index) {
                    continue;
                }
            }
            fac.add(entry.getKey(), 10);
        }
        int interval = 100;
        for (int i = 1; i <= popCount / interval; i += 1) {
            int gid = fac.get();
            int newCount = (int) ((float) interval) / WarriorConfManager.getInstance().getWarriorConf(gid).getPopulation();
            soldiers.put(gid, soldiers.getOrDefault(gid, 0) + newCount);
        }
        army.addSoldiers(soldiers);
        update(army);
        return GameUtility.convertMapToIntList(soldiers);
    }

    public Map<Integer, Integer> cureSoldier(long userId, long activityId, Integer speedUpTime) {
        boolean log = false;
        UserEmergencyTrainingArmy army = findArmy(userId, activityId);
        Assertion.isFalse(army.getWoundedMap().isEmpty(), RPCErrorType.ErrorDataError, "user %d activity %d wounded empty", userId, activityId);
        EmergencyTrainingActivityConf conf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        int rate = conf.getRecruitWarriorTimeRate();
        int totalTime = calcFinishTime(army.getWoundedMap(), rate);
        long now = Time.nowLong();
        int cureTime = (int) ((now - army.getStartCureTime()) / Time.Second);
        if (speedUpTime != null) {
            cureTime += speedUpTime;
        } else {
            Assertion.isTrue(cureTime >= Math.min(conf.getCureCollectPopulation(), totalTime), RPCErrorType.ErrorDataError, "user %d cureTime %d totalTime %d", userId, cureTime, totalTime);
        }
        if (log) {
            LoggerService.debug("ET cureSoldiers totalTime {} cureTime {} speedUpTime {}", totalTime, cureTime, speedUpTime != null ? speedUpTime.intValue() : 0);
        }
        Map<Integer, Integer> cureSoldiers = new HashMap<>();
        if (cureTime >= totalTime) {
            cureSoldiers.putAll(army.getWoundedMap());
        } else {
            List<Map.Entry<Integer, Integer>> sortedList = new ArrayList<>(army.getWoundedMap().entrySet());
            sortedList.sort((a, b) -> compareBySoldierType(a.getKey(), b.getKey()));
            cureSoldiers(cureSoldiers, rate, cureTime, totalTime, sortedList, log);
        }
        army.addSoldiers(cureSoldiers);
        army.removeWoundeds(cureSoldiers);
        army.setStartCureTime(now);
        EmergencyTrainingArmyService.instance.update(army);
        return cureSoldiers;
    }

    private int cureSoldiers(Map<Integer, Integer> cureSoldiers, int rate, int cureTime, int totalTime, List<Map.Entry<Integer, Integer>> sortedList, boolean log) {
        float leftTime = 0f;
        int totalCurePop = 0;
        for (Map.Entry<Integer, Integer> entry : sortedList) {
            int gid = entry.getKey();
            int count = entry.getValue(); // 总伤兵
            WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(gid);
            int pop = soldierConf.getPopulation() * count; // 总人口数
            float curePerTime = soldierConf.getPopulation() / (soldierConf.getRecruitTime() * rate / ConstantConfig.base_percent_value);  // 单位时间治疗人口数 pop/time
            float curePop = ((float) cureTime / totalTime) * pop;
            int cureCount = (int) (curePop / soldierConf.getPopulation()); // 治疗数量
            if (cureCount > 0) {
                totalCurePop += cureCount * soldierConf.getPopulation(); // 总治疗人口数
                leftTime += ((curePop - cureCount * soldierConf.getPopulation()) / curePerTime); // (应治疗人口数(浮点) - 实际治疗人口数(整形)) 计算出需要补充的治疗时间
                cureSoldiers.put(gid, cureCount);
                if (log) {
                    LoggerService.debug("gid {} count {} cureTime {} totalTime {} soldierConf.getPopulation() {} soldierConf.getRecruitTime() {} pop {} rate {} curePerTime {} " +
                                    "curePop {} cureCount {}", gid, count, cureTime, totalTime, soldierConf.getPopulation(), soldierConf.getRecruitTime(), pop, rate, curePerTime,
                            curePop, cureCount);
                }
            }
        }
        if (log) {
            LoggerService.debug("ET cureSoldiers 1 cureSoldiers {}", cureSoldiers);
            LoggerService.debug("ET cureSoldiers 1 wounded {}", sortedList);
            LoggerService.debug("ET cureSoldiers 1 leftTime {}", leftTime);
        }

        float[] curePopAndLeftTime = new float[] { totalCurePop, leftTime };
        for (Map.Entry<Integer, Integer> entry : sortedList) {
            int gid = entry.getKey();
            int wounded = entry.getValue();
            int cured = cureSoldiers.getOrDefault(gid, 0);
            WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(gid);
            float curePerTime = soldierConf.getPopulation() / (soldierConf.getRecruitTime() * rate / ConstantConfig.base_percent_value); // 单位时间治疗人口数 pop/time
            float curePop = curePerTime * curePopAndLeftTime[1];
            if (curePop < 1) {
                continue;
            }

            curePopAndLeftTime = adjustCureCountAndUpdate(gid, wounded, cured, soldierConf, curePop, curePerTime, cureSoldiers, curePopAndLeftTime, log);
            if (log) {
                LoggerService.debug("ET cureSoldiers 2 cureSoldiers {}", cureSoldiers);
                LoggerService.debug("ET cureSoldiers 2 wounded {}", sortedList);
                LoggerService.debug("ET cureSoldiers 2 leftTime {}", curePopAndLeftTime[1]);
            }
        }
        return (int) curePopAndLeftTime[0];
    }

    private float[] adjustCureCountAndUpdate(int gid, int wounded, int cured, WarriorConf soldierConf, float curePop, float curePerTime, Map<Integer, Integer> cureSoldiers,
                                             float[] curePopAndLeftTime, boolean log) {
        int cureCount = (int) (curePop / soldierConf.getPopulation()); // 剩余时间可治疗单位数
        int totalCurePop = (int) curePopAndLeftTime[0];
        float leftTime = curePopAndLeftTime[1];
        if (log) {
            LoggerService.debug("adjustCureCountAndUpdate cureCount {}", cureCount);
            LoggerService.debug("adjustCureCountAndUpdate cureCount {}", (cureCount + cured));
            LoggerService.debug("adjustCureCountAndUpdate cureCount {}", wounded);
        }
        if (cureCount == 0) {
            return new float[] { totalCurePop, leftTime };
        }

        if (cureCount + cured > wounded) {
            cureCount = wounded - cured;
            totalCurePop += (cureCount * soldierConf.getPopulation());
            cureSoldiers.put(gid, wounded);
        } else {
            cureSoldiers.put(gid, cured + cureCount);
            totalCurePop += (cureCount * soldierConf.getPopulation());
        }
        leftTime -= ((float) cureCount * soldierConf.getPopulation() / curePerTime);
        return new float[] { totalCurePop, leftTime };
    }

    private int compareBySoldierType(int gid1, int gid2) {
        WarriorConf conf1 = WarriorConfManager.getInstance().getWarriorConf(gid1);
        WarriorConf conf2 = WarriorConfManager.getInstance().getWarriorConf(gid2);
        return conf1.getWtype().id() - conf2.getWtype().id();
    }


    public int calcFinishTime(Map<Integer, Integer> soldiers, int rate) {
        long useTime = 0l;
        for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
            int gid = entry.getKey();
            int c = entry.getValue();
            WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(gid);
            long t = soldierConf.getRecruitTime();
            useTime += (long) ((float) (t * c * rate) / ConstantConfig.base_percent_value);
        }
        return (int) useTime;
    }

    public void logSoldier(long userId, long activityId, String oprName, Map<Integer, Integer> soldierMap) {
        try {
            String soldiers = GameUtility.convertIntMapToStr(soldierMap);
            String v2 = StringUtils.substring(soldiers, 0, 100);
            String v3 = "";
            String v4 = "";
            if (soldiers.length() > 100) {
                v3 = StringUtils.substring(soldiers, 100, 200);
            }
            if (soldiers.length() > 200) {
                v4 = StringUtils.substring(soldiers, 200, 300);
            }
            RewardLog log = new RewardLog(Long.valueOf(activityId).intValue() , 0, oprName, v2, v3, v4);
            log.setLogName("etActSoldier");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("user {} activityId {} add log error. soldierMap {}.", userId, activityId, GameUtility.convertIntMapToStr(soldierMap));
        }
    }

    public long calcCureSoldiersEndTime(long userId, long activityId) {
        UserEmergencyTrainingArmy army = findArmy(userId, activityId);
        if (army == null || army.getWoundedMap().isEmpty())  {
            return -1L;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        UserEmergencyTrainingActivity userActivity = EmergencyTrainingActivityService.instance.findUserActivity(userId, activityId);
        if (userActivity == null || userActivity.getCurrentStage() >= Collections.max(activityConf.getStagePassRewardsMap().keySet())) {
            return -1L;
        }
        return army.getStartCureTime() + calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate()) * Time.Second;
    }
}
