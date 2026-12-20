package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BuildQueueType;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.MainCityLevelTime;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.BuildingConf;
import com.camelgames.doomsdayserver.configs.BuildingConf.BuildingEffect;
import com.camelgames.doomsdayserver.configs.BuildingConf.BuildingLevelConf;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.EquipSynthesisConf;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChatSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishBuildingEvent;
import com.camelgames.doomsdayserver.schedule.FinishWallBurnEvent;
import com.camelgames.doomsdayserver.schedule.LoginCheckBuildingProduceEvent;
import com.camelgames.doomsdayserver.schedule.LoginCheckBuildingStartEvent;
import com.camelgames.doomsdayserver.schedule.LoginCheckCityBurnEvent;
import com.camelgames.doomsdayserver.schedule.LoginCheckCityLevelEvent;
import com.camelgames.doomsdayserver.schedule.LoginCheckResourceMineEvent;
import com.camelgames.doomsdayserver.schedule.STWarSyncWorldUserEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CityMineAddActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSkillService;
import com.camelgames.doomsdayserver.service.alliance.AllianceTechService;
import com.camelgames.doomsdayserver.service.antibot.BotDetectV4Service;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.building.BuildingOperator;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomBuffService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.minigame.UserMiniGameService;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class CityService {
    public static CityService instance;
    GameStorageManager storageManager;
    ConcurrentHashMap<Integer, AtomicInteger> cityLevelMap = new ConcurrentHashMap<Integer, AtomicInteger>();

    public CityService() {
        instance = this;
    }

    // 用户建造建筑
    public Building createBuilding(UserInfo uInfo, int gid, int position, boolean directComplete, boolean useMojo) {
        checkBuildingPosition(uInfo, gid, position);// 检查建筑位置
        checkBuildingCountValid(uInfo, gid);// 检查此建筑数量.
        checkBuildingPreCondition(uInfo, gid, 0);// 检查此建筑需求的前置建筑及等级
        if(gid == GlobalType.cityHightechBarrack.getId()){
            checkBuildingPreTech(uInfo, gid, 13);//检查此建筑需求的前置科技及等级
        }else {
            checkBuildingPreTech(uInfo, gid, 1);//检查此建筑需求的前置科技及等级
        }

        BuildingConf conf = BuildingConfManager.getInstance().getBuildingConfByGid(gid);

        Building building = new Building();
        building.setGid(gid);
        building.setUserId(uInfo.getId());
        building.setStatus(GameEnums.BuildingStatus.construct);
        building.setBuildPosition(position);
        building.setLevel(conf.getMinLevel());
        building.setCanRequestHelp(true);
        BuildingLevelConf lvConf = BuildingConfManager.getInstance().getBuildingLevelConf(conf, conf.getMinLevel());
        if (lvConf == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "checkBuildinglvConf error , lvConf  :" + lvConf + ", userid= :" + uInfo.getId() + " buildGid=" + gid);
        }

        int useTime = lvConf.getUseTime();
        float timeOff = CityService.instance.getUserEffectValue(uInfo, TechEffectType.constructionSpeed) / ConstantConfig.base_percent_value;
        useTime = (int) (useTime * (1 - timeOff));

        building.setFinishTime(Time.nowInt() + useTime);
        building.setStatus(GameEnums.BuildingStatus.construct);

        if (directComplete) {// 立即完成不占队列
            building.setBuildQueue(BuildQueueType.None);
            UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.SpeedUp, useTime / 60);
            AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.buildingSpeedUp.id(), useTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.buildingSpeedUp, useTime / 60);
            //黑五加速
            ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BigHitActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            UraniumWishCardActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP.id(), useTime / 60);
            BuildActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ActivityService.instance.recordAnniCakeTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
            ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.SPEED_UP, useTime / 60);
        } else {
            BuildQueueService.instance.checkBuildingBuildQueueNum(uInfo);
            BuildQueueService.instance.setBuildingQueue(uInfo, building);
        }
        create(building);
        List<Reward> cost = new ArrayList<Reward>(lvConf.getBuildCost());
        cost = FadeCardService.instance.reduceCost(uInfo, cost);
        building.setHistoryFlag(1);
        building.addHistoryRewards(cost);
        update(building);
        if (directComplete) {
            useTime = Math.max(0, useTime - RewardService.getInstance().getUserFreeAccelerationTime(uInfo));
            cost.add(new Reward(GlobalType.mojo, RewardService.getInstance().getMojoByTime(uInfo, useTime)));
            RewardService.getInstance().payBuyNotEnoughResource(uInfo, cost);
            BuildingOperator.wrapBuildingOperator(building).harvestContruct();
        } else {
            if (useMojo) {
                RewardService.getInstance().payBuyNotEnoughResource(uInfo, cost);
            } else {
                RewardService.getInstance().pay(uInfo, cost);
            }
            FinishBuildingEvent event = new FinishBuildingEvent(building.getUserId(), building.getId(), building.getFinishTime(), building.getStatus());
            ScheduleEventManager.instance.submit(event);
        }
        addBuildTimeLeftLog(building, "create");

        // 检测脱机脚本
        if (uInfo.isLocalUser()) {
            BotDetectV4Service.instance.record(uInfo.getId(), building.getGid(), building.getLevel(), building.getBuildPosition());
        }

        return building;
    }

    public void createInitBuilding(UserInfo user, int gid, int lv, int count, int pos) {
        for (int x = 0; x < count; x++) {
            Building build = new Building();
            build.setGid(gid);
            build.setUserId(user.getId());
            build.setLevel(lv);
            build.setStatus(GameEnums.BuildingStatus.idle);
            build.setFinishTime(Time.nowInt());
            build.setBuildPosition(pos);
            build.setBuildQueue(BuildQueueType.None);
            storageManager.create(build);
        }

        RankingManager.instance.recordRanking(RankInfoType.UserMajorCityLevel, user.getId());
    }

    public void checkBuildingCountValid(UserInfo uInfo, int gid) {
        // 建筑数量
        Building majorCity = getBuilding(uInfo, GlobalType.cityMajorCity.getId());
        int buildingCount = BuildingConfManager.getInstance().buildingTotalCount(gid, majorCity.getLevel());
        int ownNum = getBuildingCount(uInfo, gid);
        if (buildingCount <= ownNum) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "checkBuildingCount error , buildingCount  :" + buildingCount + ", ownNum :" + ownNum);
        }
    }

    public boolean positionIdle(UserInfo user, int pos) {
        List<Building> list = getBuildings(user);
        for (Building b : list) {
            if (b.getBuildPosition() == pos) {
                return false;
            }
        }
        return true;
    }

    public void checkBuildingPosition(UserInfo user, int gid, int pos) {
        Assertion.isTrue(GlobalType.cityMajorCity.id() != gid && GlobalType.cityWall.id() != gid, "Major City , Or Wall is the initatied building, not allowed to be created by user");
        if (positionIdle(user, pos)) {
            BuildingConf conf = BuildingConfManager.getInstance().getBuildingConfByGid(gid);
            conf.checkPos(pos);
            UserLandService.instance.checkPosition(user, pos, gid);
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorPositionNotIdleInCity, "CityService.checkBuildingPosition position used UserId=[" + user.getId() + "] Gid=[" + gid + "]");
        }
    }

    public void checkBuildingPreCondition(UserInfo user, int gid, int lv) {
        List<Reward> preMap = BuildingConfManager.getInstance().getBuildingPreCondition(gid, lv);
        if (preMap != null) {
            for (Reward condition : preMap) {
                if (!checkBuildingByGidAndLv(user, condition.getId(), condition.getLevel())) {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError, " CityService.checkBuildingPreCondition gid=[" + gid + "] level=[" + lv + "] need condition.id=[" + condition.getId()
                            + "] condition.level=[" + condition.getLevel() + "]");
                }
            }
        }
    }
    /**
     * 检查前置科技
     * @param user
     * @param gid
     * @param lv
     */
    public void checkBuildingPreTech(UserInfo user, int gid, int lv) {
        List<Reward> preMap = BuildingConfManager.getInstance().getBuildingPreTech(gid, lv);
        if (preMap != null) {
            for (Reward condition : preMap) {
            	AcademyTech tech = AcademyTechService.instance.getAcademyTech(user.getId());
                if (tech.getLevel(condition.getId()) < condition.getLevel()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError, " CityService.checkBuildingPreTech gid=[" + gid + "] level=[" + lv + "] need condition.id=[" + condition.getId()
                            + "] condition.level=[" + condition.getLevel() + "]");
                }
            }
        }
    }

    public int getCityLevel(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user != null) {
            return user.getCityLevel();
        }
        return 0;
    }

    public int getBuildingCount(UserInfo uInfo, Integer buildingType) {
        int count = 0;
        List<Building> list = storageManager.query(Building.class, uInfo.getId());
        for (Building building : list) {
            if (building.getGid() == buildingType) {
                count++;
            }
        }
        return count;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(Building building) {
        storageManager.create(building);
        CommonResponse.addCreateView(building.getUserId(), ViewService.instance.createBuildingView(building));
    }

    public void update(Building building) {
        storageManager.update(building);
        if (building.getGid() == GlobalType.cityMajorCity.getId()) {
            WorldUserManager.getInstance().refreshUser(building.getUserId());
            //WorldUser worldUser = WorldUserManager.getInstance().getUserRead(building.getUserId());
            LoggerService.debug( "AAAA worlduser city level changed:{}", building.getLevel());
            CommonResponse.getUpdate(building.getUserId()).miniGameHighLight = UserMiniGameService.instance.getTips(building.getUserId());
            AcClActivityService.instance.processInitWhenCityLvChange(building.getUserId());
            AcCumuLoginActivityService.instance.checkCityLevel(building.getUserId());
            ActCollectionService.instance.checkCityLevel(building.getUserId());
            CommonResponse.getUpdate(building.getUserId()).cityLvGiftPackage = ItemService.instance.hasCityLvGiftPackage(building.getUserId());
        }
        CommonResponse.addUpdateView(building.getUserId(), ViewService.instance.createBuildingView(building));
    }

    public void delete(Building building) {
        storageManager.delete(building);
        CommonResponse.addDeleteView(building.getUserId(), ViewBuilding.class, building.getId());
    }

    public List<Building> getBuildings(UserInfo uInfo) {
        return getBuildings(uInfo.getId());
    }

    public List<Building> getBuildings(long userId) {
        return this.storageManager.query(Building.class, userId);
    }

    public Building getBuildingByPos(UserInfo user, int pos) {
        List<Building> buildings = this.getBuildings(user.getId());
        for (Building building : buildings) {
            if (building.getBuildPosition() == pos) {
                return building;
            }
        }
        return null;
    }

    public Building getBuildingById(UserInfo uInfo, long buildingId) {
        Building building = storageManager.get(Building.class, uInfo.getId(), buildingId);
        if (building == null) {
            return null;
        }
        if (building.getUserId() != uInfo.getId()) {
            LoggerService.error("building {} not user's {}, ip {}", buildingId, uInfo.getId(), AccountExtService.instance.getUserIp(uInfo.getId()));
            return null;
        }
        return building;
    }

    public List<Building> getBuildings(UserInfo user, int gid) {
        List<Building> list = getBuildings(user);
        List<Building> result = new ArrayList<Building>();
        for (Building build : list) {
            if (build.getGid() == gid) {
                result.add(build);
            }
        }
        return result;
    }

    public Building getBuilding(UserInfo user, int gid) {
        List<Building> list = getBuildings(user);
        for (Building build : list) {
            if (build.getGid() == gid) {
                return build;
            }
        }
        return null;
    }

    public boolean checkBuildingByGidAndLv(UserInfo user, int gid, int lv) {
        List<Building> list = getBuildings(user);
        for (Building build : list) {
            if (build.getGid() == gid && build.getLevel() >= lv) {
                return true;
            }
        }
        return false;
    }

    public Map<Long, Building> getBuildingMap(UserInfo uInfo) {
        List<Building> list = getBuildings(uInfo);
        Map<Long, Building> map = new HashMap<Long, Building>();
        for (Building build : list) {
            map.put(build.getId(), build);
        }
        return map;
    }

    public int getUsedPopulation(long uid) {
        // 所有使用士兵的业务都要进行计算
        UserInfo uInfo = AccountService.instance.getUserInfo(uid);
        int usedPopulation = 0;
        usedPopulation += getProducedPopulation(uInfo);
        return usedPopulation;

    }

    // 生产中的兵力
    public int getProducedPopulation(UserInfo uInfo) {
        List<Building> buildings = getBuildings(uInfo);
        int population = 0;
        for (Building b : buildings) {
            if (!b.isProducing()) {
                continue;
            }
        }
        return population;
    }

    public int getResourceOfResourceBuilding(UserInfo user, Building building) {
        if (!(GlobalType.isCityResourceBuilding(building.getGid()) || GlobalType.isCityMagicCrystalOre(building.getGid()))) {
            throw RPCExceptions.unknow();
        }
        if (!building.isIdle()) {
            return 0;
        }
        GlobalType buildingType = GlobalType.get(building.getGid());
        GlobalType productionType = GlobalType.getResourceTypeByBuildingType(buildingType);
        String prefix = productionType.name();
        TechEffectType amountAddType = TechEffectType.valueOf(prefix + "Production");
        TechEffectType percentAddType = TechEffectType.valueOf(prefix + "ProductionPercent");
        TechEffectType stockType = TechEffectType.valueOf(prefix + "Stock");
        int amountAddValue = BuildingConfManager.getInstance().getBuildingEffect(building, amountAddType);

        int percentAddValue = CityService.instance.getUserEffectValue(user, percentAddType);
        if(!GlobalType.isCityMagicCrystalOre(building.getGid())){
            percentAddValue += CityService.instance.getUserEffectValue(user, TechEffectType.resProductionRate);
        }

        int time = Math.max(0, Time.nowInt() - building.getFinishTime());
        int stock = BuildingConfManager.getInstance().getBuildingEffect(building, stockType);
        stock = (int) (stock * (1.0 + percentAddValue / ConstantConfig.base_percent_value));
        if (GlobalType.isCityMagicCrystalOre(building.getGid()) && UraniumCardService.instance.isTakeEffect(user)) {
            stock += GlobalConf.instance.getUraniumMineCardSaveMax();
        }
        if (user.isDeadAccount()) {
            stock = (int) (stock * 0.3);
            amountAddValue = (int) (amountAddValue * 0.3);
        }
        int count = (int) (amountAddValue * (1.0 + percentAddValue / ConstantConfig.base_percent_value) * time / ConstantConfig.seconds_per_hour);
        count = Math.min(stock, count);
        float activityAddRate = CityMineAddActivityManager.instance.getAddRate(productionType, building.getFinishTime(), Time.nowInt());
        float reduceRate = UserBindIDCardService.instance.getResourceReduceRate(user, building.getGid());
        count = (int) (count * (1 + activityAddRate) * (1 - reduceRate));
        return count;
    }

    public int setResourceOfResouceBuilding(UserInfo user, Building building, int count) {
        if (!(GlobalType.isCityResourceBuilding(building.getGid()) || GlobalType.isCityMagicCrystalOre(building.getGid()))) {
            throw RPCExceptions.unknow();
        }
        if (!building.isIdle()) {
            return 0;
        }
        GlobalType buildingType = GlobalType.get(building.getGid());
        GlobalType productionType = GlobalType.getResourceTypeByBuildingType(buildingType);
        String prefix = productionType.name();
        TechEffectType amountAddType = TechEffectType.valueOf(prefix + "Production");
        TechEffectType percentAddType = TechEffectType.valueOf(prefix + "ProductionPercent");
        TechEffectType stockType = TechEffectType.valueOf(prefix + "Stock");
        int percentAddValue = CityService.instance.getUserEffectValue(user, percentAddType);
        percentAddValue += CityService.instance.getUserEffectValue(user, TechEffectType.resProductionRate);
        int stock = BuildingConfManager.getInstance().getBuildingEffect(building, stockType);
        stock = (int) (stock * (1.0 + percentAddValue / ConstantConfig.base_percent_value));
        int amountAddValue = BuildingConfManager.getInstance().getBuildingEffect(building, amountAddType);

        if (user.isDeadAccount()) {
            stock = (int) (stock * 0.3);
            amountAddValue = (int) (amountAddValue * 0.3);
        }
        count = Math.min(stock, count);
        int time = (int) (count * ConstantConfig.seconds_per_hour / (amountAddValue * (1.0 + percentAddValue / ConstantConfig.base_percent_value)));
        if (time > 0) {
            LoggerService.debug("set robresource user:{},building:{},leftCount:{},time:{},productionType:{}", user.getId(), building.getId(), count, time, productionType);
        }
        building.setFinishTime(Time.nowInt() - time);
        update(building);
        return count;
    }

    public void processLogin(UserInfo user) {
        checkCityNodeExist(user, true);
        checkAndInitBuildings(user);

        LoginCheckBuildingStartEvent checkEvent = new LoginCheckBuildingStartEvent(user.getId());
        if (!ScheduleEventManager.instance.hasFuture(checkEvent.getId())) {
            ScheduleEventManager.instance.submit(checkEvent);
        }

        LoginCheckResourceMineEvent resEvent = new LoginCheckResourceMineEvent(user.getId());
        if (!ScheduleEventManager.instance.hasFuture(resEvent.getId())) {
            ScheduleEventManager.instance.submit(resEvent);
        }

        LoginCheckBuildingProduceEvent proEvent = new LoginCheckBuildingProduceEvent(user.getId());
        if (!ScheduleEventManager.instance.hasFuture(proEvent.getId())) {
            ScheduleEventManager.instance.submit(proEvent);
        }

        LoginCheckCityLevelEvent cityLvlEvent = new LoginCheckCityLevelEvent(user.getId());
        if (!ScheduleEventManager.instance.hasFuture(cityLvlEvent.getId())) {
            ScheduleEventManager.instance.submit(cityLvlEvent);
        }

        if (needCheckCityBurn(user)) {
            LoginCheckCityBurnEvent event = new LoginCheckCityBurnEvent(user.getId());
            if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
                ScheduleEventManager.instance.submit(event);
            }
        }
        checkDuplicateBuildings(user);
        checkEquipProduction(user);
    }
    
    private void checkEquipProduction(UserInfo user) {
        Building b = this.getBuilding(user, GlobalType.citySoulForge.getId());
        if (b == null || b.getStatus() != BuildingStatus.producing || b.getProduction() == null || b.getProduction().size() == 0) {
            return;
        }
        BuildingProduction bp = b.getProduction().get(0);
        EquipSynthesisConf conf = ConfigManager.getInstance().getEquipSynthesisConfMap().get(bp.getProductionType());
        int useTime = conf.getTime();
        float timeOff = CityService.instance.getUserEffectValue(user, TechEffectType.forgingTime) / ConstantConfig.base_percent_value;
        int realNeedTime = (int) (useTime * (1 - timeOff));
        int now = Time.nowInt();
        if (b.getFinishTime() - now > realNeedTime) {
            b.setFinishTime(now + realNeedTime);
            this.update(b);
            FinishBuildingEvent event = new FinishBuildingEvent(user.getId(), b.getId(), b.getFinishTime(), b.getStatus());
            ScheduleEventManager.instance.submit(event);
        }
    }

    private boolean needCheckCityBurn(UserInfo user) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        if (mapNode.isCity() && mapNode.getUserId() == user.getId()) {
            WallInfo wall = WallService.instance.getWallInfo(user);
            if (wall == null) {
                return false;
            }
            CityNode cityNode = (CityNode) mapNode;
            return cityNode.isBurning() && !wall.isBurning();
        } else {
            return false;
        }
    }

    private void checkDuplicateBuildings(UserInfo user) {
        List<Integer> checkGids = new ArrayList<Integer>();
        checkGids.add(GlobalType.cityBarracks.id());
        checkGids.add(GlobalType.cityMachineBarrack.id());
        List<Building> buildings = this.getBuildings(user.getId());
        Map<String, List<Building>> m = new HashMap<String, List<Building>>();
        for (Building b : buildings) {
            if (checkGids.contains(b.getGid())) {
                String key = b.getGid() + "_" + b.getBuildPosition();
                List<Building> list = m.get(key);
                if (list == null) {
                    list = Lists.newArrayList();
                    m.put(key, list);
                }
                list.add(b);
            }
        }
        for (List<Building> list : m.values()) {
            if (list.size() >= 2) {
                checkDuplicateBuildings(list);
            }
        }
    }

    private void checkDuplicateBuildings(List<Building> list) {
        Building secondBuilding = list.get(0);
        for (int i = 1; i < list.size(); ++i) {
            Building b = list.get(i);
            if (b.getId() > secondBuilding.getId()) {
                secondBuilding = b;
            }
        }
        if (secondBuilding.isIdle() && secondBuilding.getLevel() == 0) {
            LoggerService.error("remove duplicate building! user=" + secondBuilding.getUserId() + " gid=" + secondBuilding.getGid() + " pos="
                    + secondBuilding.getBuildPosition() + " id=" + secondBuilding.getId(), new RuntimeException());
            this.delete(secondBuilding);
        } else {
            LoggerService.error("find duplicate building and can not removed! user=" + secondBuilding.getUserId() + " gid=" + secondBuilding.getGid() + " pos="
                    + secondBuilding.getBuildPosition(), new RuntimeException());
        }

    }
    
    public void checkCityNodeExist(UserInfo user) {
        checkCityNodeExist(user, false);
    }

    /**
     * 
     * @param user
     * @param jumpServerCheck 检查一下可能跳服的情况
     */
    public void checkCityNodeExist(UserInfo user, boolean jumpServerCheck) {
        if (user.isDestroyIos()) {
            return;
        }
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        if (!BanService.instance.isBanUserId(user.getId())) {
            if (!mapNode.isCity() || mapNode.getUserId() != user.getId()) {
                LoggerService.error("user {} city node {} is not exist", user.getId(), user.getCityNodeId());
                createCityNode(user, jumpServerCheck);
            }
        }
    }

    public void createCityNode(UserInfo user) {
        createCityNode(user, false);
    }
    
    public void createCityNode(UserInfo user, boolean jumpServerCheck) {
        int cityLevel = CityService.instance.getBuilding(user, GlobalType.cityMajorCity.id()).getLevel();
        boolean hasFog = CityBuffService.instance.hasFog(user.getId());
        boolean hasShield = CityBuffService.instance.hasProtect(user.getId());
        CityNode cityNode = (CityNode) MapNodeManager.getInstance().createCityNode(user.getCityNodeId(), user.getId(), cityLevel, hasFog, hasShield, true, jumpServerCheck);
        WallInfo wallInfo = WallService.instance.getWallInfo(user);
        if (wallInfo.isBurning()) {
            cityNode.setBurning(true);
            cityNode.update();
            ScheduleEventManager.instance.submit(new FinishWallBurnEvent(wallInfo.getUserId(), wallInfo.getFinishBurnTime()));
        }
    }

    /**
     * 玩家初始建筑检查和更新
     */
    public void checkAndInitBuildings(UserInfo user) {
        List<Building> list = CityService.instance.getBuildings(user);
        Set<Integer> exists = Sets.newHashSet();
        for (Building build : list)
            exists.add(build.getGid());

        int tutorialIdx = AccountExtService.instance != null
                ? AccountExtService.instance.getUserTutorialIndex(user.getId()) : 0;
        boolean isTlozBlockTutorial = (tutorialIdx == 6 || tutorialIdx == 8 || tutorialIdx == 9 || tutorialIdx == 10);

        List<Integer> initBuild = GlobalConf.instance.getInitBuild();
        for (int x = 0; x < initBuild.size(); x = x + 3) {
            int gid = initBuild.get(x);
            int lvl = initBuild.get(x + 1);
            int pos = initBuild.get(x + 2);
            // Official 1.3.885 TLOZ block1.json unlocks Hospital (16842757 @ pos 3) and Barrack (16842761 @ pos 7)
            // after Area 1 Lv6 (TLOUS_Global.GetTLOZ_Part1_UnOpenSLotPos). Do not pre-create them at legacy slots.
            if (isTlozBlockTutorial && ((gid == 16842757 && pos == 3) || (gid == 16842761 && pos == 10))) {
                continue;
            }
            Building building = this.getBuildingByPos(user, pos);
            if (building == null) {
                if (exists.contains(gid)) {
                    if (!ConfigManager.getInstance().getBuildingConfMap().get(gid).isCanMove()) { // 是不可移动建筑
                        for (Building temp : list) {
                            if (temp.getGid() == gid && temp.getBuildPosition() != pos) { // 位置不对,重新初始化位置
                                temp.setBuildPosition(pos);
                                CityService.instance.update(temp);
                            }
                        }
                    }
                } else {
                    createInitBuilding(user, gid, lvl, 1, pos);
                }
            } else if (building.getGid() != gid) {
                LoggerService.error("init building error, user {} gid {}, pos {}", user.getId(), gid, pos);
            }
        }

//        checkAndInitBuildings2(user);
        checkAndInitInactiveBuilding(user);
    }

    public void checkAndInitBuildings2(UserInfo user) {
        List<Building> list = CityService.instance.getBuildings(user);
        Set<Integer> existsPos = Sets.newHashSet();
        Set<Integer> exists = Sets.newHashSet();
        for (Building build : list) {
            existsPos.add(build.getBuildPosition());
            exists.add(build.getGid());
        }

        List<Integer> initBuild2 = GlobalConf.instance.getInitBuild2();
        for (int x = 0; x < initBuild2.size(); x = x + 3) {
            int gid = initBuild2.get(x);
            int lvl = initBuild2.get(x + 1);
            int pos = initBuild2.get(x + 2);

            if (exists.contains(gid) || existsPos.contains(pos))
                continue;
            createInitBuilding(user, gid, lvl, 1, pos);
            exists.add(gid);
            existsPos.add(pos);
        }

        WorldUserManager.getInstance().refreshUser(user.getId());
    }

    // chech if user has a building whose type == gid
    public boolean hasBuilding(UserInfo attackUser, int gid) {
        return getBuilding(attackUser, gid) != null;
    }

    public Building getMaxLevelBuilding(UserInfo uInfo, int gid) {
        List<Building> list = storageManager.query(Building.class, uInfo.getId());
        Building retBuilding = null;
        for (Building building : list) {
            if (building.getGid() != gid) {
                continue;
            }
            if (retBuilding == null) {
                retBuilding = building;
            } else {
                if (retBuilding.getLevel() < building.getLevel()) {
                    retBuilding = building;
                }
            }
        }
        return retBuilding;
    }

    public boolean stageTaskUpLevelBuilding(UserInfo uInfo, int gid,int targetLevel) {
        List<Building> list = storageManager.query(Building.class, uInfo.getId());
        for (Building building : list) {
            if (building.getGid() != gid) {
                continue;
            }
            if((building.getLevel()+2) == targetLevel && building.isUpgrade()){
                return true;
            }
        }
        return false;
    }
    
    public int getTowerLevel(long userId) {
        int level = 0;
        List<Building> list = storageManager.query(Building.class, userId);
        for (Building build : list) {
            if (build.getGid() == GlobalType.cityTower.id()) {
                level = build.getLevel();
                break;
            }
        }
        return level;
    }

    public HashMap<Integer, List<Building>> getGidBuildingMap(long uid) {
        List<Building> list = storageManager.query(Building.class, uid);
        HashMap<Integer, List<Building>> map = new HashMap<Integer, List<Building>>();
        for (Building b : list) {
            if (map.containsKey(b.getGid())) {
                map.get(b.getGid()).add(b);
            } else {
                List<Building> newList = new ArrayList<Building>();
                newList.add(b);
                map.put(b.getGid(), newList);
            }
        }
        return map;
    }

    public Building upgradeBuilding(UserInfo user, long id, boolean directComplete, boolean useMojo) {
        BuildingOperator bop = BuildingOperator.wrapBuildingOperator(user, id);
        bop.upgrade(directComplete, useMojo);
        Building building = bop.getBuilding();
        addBuildTimeLeftLog(building, "upgrade");
        // 检测脱机脚本
        if (user.isLocalUser()) {
            BotDetectV4Service.instance.record(user.getId(), building.getGid(), building.getLevel(), building.getBuildPosition());
        }
        return building;
    }
    
    public Building upgradeBuilding(UserInfo user, long id, int gid ,boolean directComplete, boolean useMojo, boolean userAction, Long upgradeCode) {
        OperateLogService.instance.logUpgradeVertifyInfo(user, id, gid, upgradeCode);
        return upgradeBuilding(user, id, directComplete, useMojo);
    }
    
    


    /**
     * 使用Mojo加速
     */
    public Building speedUpBuilding(UserInfo user, long id) {
        Building building = this.getBuildingById(user, id);
        Assertion.notNull(building, RPCErrorType.ErrorDataError, " CityService.speedUpBuilding not found UserBuilding userid=[%d] buildId=[%d]", user.getId(), id);
        int timeLeft = building.getTimeLeft();
        if (building.isContruct() || building.isProducing() || building.isUpgrade() || building.isDemolishing()) {
            if (!building.isProducing() && building.getGid() != GlobalType.cityRedFarm.id()) {
                timeLeft = Math.max(0, timeLeft - RewardService.getInstance().getUserFreeAccelerationTime(user));
            }
            if (timeLeft > 0) {
                BuildingOperator bop = BuildingOperator.wrapBuildingOperator(user, id);
                bop.paySpeedUp(timeLeft);
                UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SpeedUp, timeLeft / 60);
                
                if (building.isProducing()) {
                    if (GlobalType.isRecruitBuilding(building.getGid())) {
                        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.recruitmentSpeedUp.id(), timeLeft / 60);
                        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.recruitmentSpeedUp, timeLeft / 60);
                    } else if (GlobalType.isResearchBuilding(building.getGid())) {
                        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.researchSpeedUp.id(), timeLeft / 60);
                        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.researchSpeedUp, timeLeft / 60);
                    } else if (GlobalType.isHospitalBuilding(building.getGid())) {
                        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.healingSpeedUp.id(), timeLeft / 60);
                        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, timeLeft / 60);
                    }
                } else {
                    AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.buildingSpeedUp.id(), timeLeft / 60);
                    EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.buildingSpeedUp, timeLeft / 60);
                }
                UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, timeLeft / 60);
                //黑五加速
                ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), timeLeft / 60);
                BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), timeLeft / 60);
                //新手活动合集
                AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP.id(), timeLeft / 60);
                BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.SPEED_UP, timeLeft / 60);
                ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.SPEED_UP, timeLeft / 60);
                SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.SPEED_UP, timeLeft / 60);
                ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.SPEED_UP, timeLeft / 60);
            }
        }

        return speedUpBuilding(user, id, building.getTimeLeft());
    }

    public Building speedUpBuilding(UserInfo user, long id, int time) {
        BuildingOperator bop = BuildingOperator.wrapBuildingOperator(user, id);
        bop.speedUp(time);
        addBuildTimeLeftLog(bop.getBuilding(), "speed_up");
        return bop.getBuilding();
    }
    
    /**
     * 批量使用道具加速
     */
    public Building speedUpBuildingItem(UserInfo user, long id, List<Integer> speedUpItems) {
        for (int i = 0; i < speedUpItems.size(); i += 3) {
            ItemService.instance.useItemBatch(user, false, speedUpItems.get(i), speedUpItems.get(i + 1), speedUpItems.get(i + 2), id);
        }
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.UseOneKeySpeedUp, 1);
        return this.getBuildingById(user, id);
    }

    public int getFortressHp(int lv) {
        return 0;
    }

    public void cancelBuilding(UserInfo user, long id, int gid) {
        Building build = getBuildingById(user, id);
        Assertion.notNull(build, RPCErrorType.ErrorDataError, " CityService.cancelBuilding not found UserBuilding userid=[%d] buildId=[%d] gid=[%d] ", user.getId(), id, gid);

        BuildingOperator bop = BuildingOperator.wrapBuildingOperator(build);
        bop.cancel();
    }

    public void demolishBuilding(UserInfo user, long id, int gid) {
        Building build = getBuildingById(user, id);
        Assertion.notNull(build, RPCErrorType.ErrorDataError, " CityService.sellBuilding not found UserBuilding userid=[%d] buildId=[%d] gid=[%d] ", user.getId(), id, gid);

        BuildingOperator bop = BuildingOperator.wrapBuildingOperator(build);
        bop.demolish();
        addBuildTimeLeftLog(build, "demolish");
    }

    public void activeBuilding(UserInfo user, long id, int gid, boolean useMojo) {
        Building build = getBuildingById(user, id);
        Assertion.notNull(build, RPCErrorType.ErrorDataError, " CityService.sellBuilding not found UserBuilding userid=[%d] buildId=[%d] gid=[%d] ", user.getId(), id, gid);

        BuildingOperator bop = BuildingOperator.wrapBuildingOperator(build);
        bop.active(useMojo);
    }

    public void produceHarvestList(UserInfo user, List<Long> ids) {
        for (long l : ids) {
            produceHarvest(user, l);
        }
    }

    public void produceHarvest(UserInfo user, long id) {
        Building building = getBuildingById(user, id);
        if (building.canHarvest()) {
            BuildingOperator bop = BuildingOperator.wrapBuildingOperator(building);
            bop.harvestProducing();
        } else {
            LoggerService.debug("ProduceHarvest check error!user={}, gid={}, id={}, status={}", building.getUserId(), building.getGid(), building.getId(),
                    building.getStatus());
        }
    }

    public void initUserBuilding(UserInfo user) {
        WallService.instance.createUserWallInfo(user.getId());
        checkAndInitBuildings(user);
    }

    /**
     * 每个兵营的效果是单独计算的
     */
    public int getAllUpRecruit(UserInfo user, int gid, int level, int useTime) {
        this.refreshUserEffectsOnly(user);
        float offs = 0;
        float offs2 = 0;
        if (gid == GlobalType.cityHospital.getId()) {
//            double t1 = useTime;
//            double t2 = GlobalConf.instance.getCureTimePercent();
//            useTime = (int) Math.ceil((t1 * t2 / ConstantConfig.base_percent_value));
            offs = getUserEffectValue(user, TechEffectType.cureSpeed) / ConstantConfig.base_percent_value;
        } else if (gid == GlobalType.cityBarracks.getId() || gid == GlobalType.cityHightechBarrack.getId() || gid == GlobalType.cityMachineBarrack.getId()) {
            offs = getBuildingSperateUserEffect(user, TechEffectType.recruitmentSpeed, gid, level) / ConstantConfig.base_percent_value;
            for (Building b : getBuildings(user, GlobalType.cityTrainField.getId())) {
                BuildingLevelConf blc = BuildingConfManager.getInstance().getBuildingLvConfByGid(b.getGid(), b.getLevel());
                if (blc != null)
                    offs += BuildingConfManager.getInstance().getBuildingEffect(blc, TechEffectType.recruitmentSpeed.getId()) / ConstantConfig.base_percent_value;
            }
            offs2 = getUserEffectValue(user, TechEffectType.recruitmentDescSpeed) / ConstantConfig.base_percent_value;
        } else if (gid == GlobalType.cityWall.getId()) {
            offs = getUserEffectValue(user, TechEffectType.puppetRecruitmentSpeed) / ConstantConfig.base_percent_value;
        } else if (gid == GlobalType.zombiePetBuilding.getId()) {
            offs = getUserEffectValue(user, TechEffectType.angelRecruitmentSpeed) / ConstantConfig.base_percent_value;
        }else if (gid == GlobalType.cityDrillField.id()) {
            offs = getUserEffectValue(user, TechEffectType.recruitmentSpeed) / ConstantConfig.base_percent_value;
            for (Building b : getBuildings(user, GlobalType.cityTrainField.getId())) {
                BuildingLevelConf blc = BuildingConfManager.getInstance().getBuildingLvConfByGid(b.getGid(), b.getLevel());
                if (blc != null)
                    offs += BuildingConfManager.getInstance().getBuildingEffect(blc, TechEffectType.recruitmentSpeed.getId()) / ConstantConfig.base_percent_value;
            }
            offs2 = getUserEffectValue(user, TechEffectType.recruitmentDescSpeed) / ConstantConfig.base_percent_value;
        }
        int needTime = (int) Math.ceil(useTime / (1 + offs) / (1 + offs2));
        return needTime;
    }

    public void finishBuildingConstuct(long uid, long bid) {
        UserInfo uInfo = AccountService.instance.getUserInfo(uid);
        Building building = getBuildingById(uInfo, bid);
        if (!building.isContruct() && !building.isUpgrade()) {
            throw RPCExceptions.unknow();
        }
        if (building.getTimeLeft() > BuildingOperator.fault_torlent_time) {
            FinishBuildingEvent event = new FinishBuildingEvent(building.getUserId(), building.getId(), building.getFinishTime(), building.getStatus());
            ScheduleEventManager.instance.submit(event);
        }
        BuildingOperator bop = BuildingOperator.wrapBuildingOperator(building);
        if (building.isContruct())
            bop.harvestContruct();
        else if (building.isUpgrade())
            bop.harvestUpgrade();
        OfflineMsgService.instance.recordMessage(uid, NoticeType.FinishNormalQueue, building.getGid());
    }

    public void finishBuildingProduce(long uid, long bid) {
        UserInfo uInfo = AccountService.instance.getUserInfo(uid);
        Building building = getBuildingById(uInfo, bid);
        if (!building.isProducing()) {
            throw RPCExceptions.unknow();
        }
        if (building.getTimeLeft() > BuildingOperator.fault_torlent_time) {
            FinishBuildingEvent event = new FinishBuildingEvent(building.getUserId(), building.getId(), building.getFinishTime(), building.getStatus());
            ScheduleEventManager.instance.submit(event);
        }
        building.setStatus(GameEnums.BuildingStatus.harvest);
        CityService.instance.update(building);
        GlobalType gt = IdEnum.get(GlobalType.class, building.getGid());
        if (gt == GlobalType.cityAcademy) {
            int techGid = building.getProduction().get(0).getProductionType();
            OfflineMsgService.instance.recordMessage(building.getUserId(), NoticeType.TechQueueFinish, techGid);

            BuildingOperator.wrapBuildingOperator(building).harvestProducing();
        }
        
        if(gt == GlobalType.cityVehicleFactory){
            BuildingOperator.wrapBuildingOperator(building).harvestProducing();
            OfflineMsgService.instance.recordMessage(building.getUserId(), NoticeType.CarFactory, null);
        }

        if (gt == GlobalType.cityRedFarm) {
            BuildingOperator.wrapBuildingOperator(building).continueProducing();
        }

        if (gt == GlobalType.cityWall) {
//            int techGid = building.getProduction().get(0).getProductionType();
//            OfflineMsgService.instance.recordMessage(building.getUserId(), NoticeType.DefenseTower, techGid);
            BuildingOperator.wrapBuildingOperator(building).harvestProducing();
        }

        if (gt == GlobalType.cityBarracks || gt == GlobalType.zombiePetBuilding || gt == GlobalType.cityMachineBarrack || gt == GlobalType.cityHightechBarrack) {
            OfflineMsgService.instance.recordMessage(uid, NoticeType.FinishRecurit, 0);
        }
        if (gt == GlobalType.cityBarracks){
            TutorialService.instance.recordTutorTask(uid, TutorialType.TotalRecruitInfantry, 0, 1);
        }
        if(gt == GlobalType.cityHospital){
            OfflineMsgService.instance.recordMessage(uid, NoticeType.WarriorTreatment, 0);
        }
    }

    public Map<Integer, Long> getStoreProtectRes(UserInfo user) {
        Map<Integer, Long> protect = new HashMap<Integer, Long>();
        float addRate = getUserEffectValue(user, TechEffectType.storeCapacity) / ConstantConfig.base_percent_value;
        protect.put(GlobalType.oil.getId(), (long) (getUserEffectValue(user, TechEffectType.oilProtection) * (1 + addRate)));
        protect.put(GlobalType.food.getId(), (long) (getUserEffectValue(user, TechEffectType.foodProtection) * (1 + addRate)));
        protect.put(GlobalType.iron.getId(), (long) (getUserEffectValue(user, TechEffectType.ironProtection) * (1 + addRate)));
        protect.put(GlobalType.rareEarth.getId(), (long) (getUserEffectValue(user, TechEffectType.rareEarthProtection) * (1 + addRate)));
        return protect;
    }

    public int getUserBuildingPower(UserInfo user) {
        int result = 0;
        List<Building> blist = getBuildings(user);
        for (Building b : blist) {
            if (!b.isContruct()) {// 非初始建造的, 都应计算在内
                result += BuildingConfManager.getInstance().getBuildingFightPower(b.getGid(), b.getLevel());
            }
        }
        result += DefenceTowerService.instance.getTowerPower(user.getId());
        return result;
    }

    public int getUserBuildFightPower(UserInfo user) {
        int result = 0;
        List<Building> list = getBuildings(user);
        for (Building b : list) {
            if (!b.isContruct())
                result += BuildingConfManager.getInstance().getBuildingFightPower(b.getGid(), b.getLevel());
        }
        return result;
    }

    public List<ViewReinforceTroop> getReinforceTroops(UserInfo user) {
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        MapNode city = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        if (city.getDefendTroops().size() > 0) {
            List<TroopInfo> troops = TroopService.instance.getReinforcingTroops(city);
            result = ViewService.instance.createAllReinforceToopMessage(troops);
        }
        return result;
    }

    public int getHospitalCapacity(UserInfo user) {
        int cap = CityService.instance.getUserEffectValue(user, TechEffectType.woundedCapacity);
        cap *= 1 + CityService.instance.getUserEffectValue(user, TechEffectType.woundedCapacityRate) / ConstantConfig.base_percent_value;
        cap += AlliBattleTechService.instance.getTechEffectValue(user, TechEffectType.woundedCapacity);
        cap += CityService.instance.getUserEffectValue(user, TechEffectType.woundedExtraCapacity);
        return cap;
    }

    public int getHospitalCapacityLeft(UserInfo user, boolean logToDb) {
        Map<Integer, Integer> woundedMap = getNormalHospitalMap(user);
//        int woundedCount = WarriorConfManager.getInstance().getSoldierCount(woundedMap);
        int woundedPop = WarriorConfManager.getInstance().getWarriorPopulation(woundedMap);
        int capaticy = getHospitalCapacity(user);
        int left = Math.max(0, capaticy - woundedPop);
        LoggerService.debug("user {} hospital capaticy max {} left {} current {} wounded {}", user.getId(), capaticy, left, woundedPop,
                GameUtility.convertIntMapToStr(woundedMap));
        if (logToDb) {
            logHospitalCapacityLeft(user.getId(), woundedPop, capaticy, left);
        }
        return left;
    }
    
    public Map<Integer, Integer> getNormalHospitalMap(UserInfo user){
    	Army army = ArmyService.instance.getUserArmy(user.getId());
    	Map<Integer, Integer> resultMap = new HashMap<>();
    	if(army.getZombieHospitalReset() == 1) {
    		resultMap = army.getWoundedMap();
    	}else {
    		Map<Integer, Integer> woundedMap = ArmyService.instance.getUserArmyWoundeds(user.getId());
            ZombiePetHospital zombiePetHospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
            Map<Integer, Integer> zombieHospitalMap = Maps.newHashMap();
            if(zombiePetHospital != null){
                zombieHospitalMap = zombiePetHospital.getWoundedMap();
            }
            resultMap = GameUtility.dec(woundedMap, zombieHospitalMap);
    	}
        
        
        return resultMap;
    }
    
    public Map<Integer, Integer> getNormalHospitalMapRead(UserInfo user){
    	Army army = ArmyService.instance.getUserArmyRead(user.getId());
    	Map<Integer, Integer> resultMap = new HashMap<>();
    	if(army.getZombieHospitalReset() == 1) {
    		resultMap = army.getWoundedMap();
    	}else {
    		Map<Integer, Integer> woundedMap = ArmyService.instance.getUserArmyWoundedsRead(user.getId());
            ZombiePetHospital zombiePetHospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
            Map<Integer, Integer> zombieHospitalMap = Maps.newHashMap();
            if(zombiePetHospital != null){
                zombieHospitalMap = zombiePetHospital.getWoundedMap();
            }
            resultMap = GameUtility.dec(woundedMap, zombieHospitalMap);
		}
        
        
        return resultMap;
    }
    
    public int getZombieHospitalCapacity(UserInfo user) {
        int cap = CityService.instance.getUserEffectValue(user, TechEffectType.ZombieHospitalCapacity);
        return cap;
    }
    
    public int getZombieHospitalCapacityLeft(UserInfo user) {
        ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
        if(hospital == null){
            LoggerService.error("user {} ZombiePetHospital not exist ", user.getId());
            return 0;
        }
       
        Map<Integer, Integer> woundedMap = hospital.getWoundedMap();
        int woundedPop = WarriorConfManager.getInstance().getWarriorPopulation(woundedMap);
        int capaticy = getZombieHospitalCapacity(user);
        int left = Math.max(0, capaticy - woundedPop);
        LoggerService.debug("user {} ZombieHospital capaticy max {} left {} current {} wounded {}", user.getId(), capaticy, left, woundedPop,
                GameUtility.convertIntMapToStr(woundedMap));
        return left;
    }

    public int getWarriorTrainCount(UserInfo user) {
        int result = GlobalConf.instance.getRecruitWarriorBaseCount();
        List<Building> list = getBuildings(user, GlobalType.cityTrainField.getId());
        result += BuildingConfManager.getInstance().getBuildingEffect(list, TechEffectType.recruitLimit);
        return result;
    }

    public int getUserEffectValue(UserInfo userInfo, TechEffectType effectType) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userInfo.getId());
        if (worldUser.getTechEffects() == null) {
            refreshUserEffects(userInfo);
            worldUser = WorldUserManager.getInstance().getUserRead(userInfo.getId());
        }
        return worldUser.getTechEffect(effectType.getId());
    }

    public int getBuildingSperateUserEffect(UserInfo userInfo, TechEffectType effectType, int buildGid, int level) {
        if (!TechEffectType.BuildingSperateTech.contains(effectType)) {
            throw RPCExceptions.unknow();
        }
        int effectValue = getUserEffectValue(userInfo, effectType);
        List<BuildingEffect> beLsit = BuildingConfManager.getInstance().getBuildingLvConfByGid(buildGid, level).getEffects();
        for (BuildingEffect be : beLsit) {
            if (be.getEffectGid() == effectType.id()) {
                effectValue += be.getValues();
            }
        }
        return effectValue;
    }

    public List<Integer> getUserEffects(UserInfo userInfo) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userInfo.getId());
        if (worldUser.getTechEffects() == null) {
            refreshUserEffects(userInfo);
            worldUser = WorldUserManager.getInstance().getUserRead(userInfo.getId());
        }
        List<Integer> ret = new ArrayList<Integer>();
        for (Entry<Integer, Integer> entry : worldUser.getTechEffects().entrySet()) {
            ret.add(entry.getKey());
            ret.add(entry.getValue());
        }
        return ret;
    }

    public Map<String, Map<Integer, Integer>> getUserEffectMapBySource(UserInfo userInfo) {
        Map<String, Map<Integer, Integer>> mapBySource = Maps.newHashMap();
        if (userInfo != null) {
            addToMap("hero", mapBySource, HeroService.instance.getHeroOfficerEffect(userInfo));
            addToMap("heroSkin", mapBySource, HeroService.instance.getHeroSkinEffect(userInfo));
            addToMap("heroEquip", mapBySource, com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.instance.getHeroEquipmentEffects(userInfo.getId()));
            addToMap("prosper", mapBySource,RefugeeService.instance.getProsperEffect(userInfo));
            addToMap("worldStage", mapBySource,WorldStageService.instance.getWorldStageEffect());
            addToMap("viceCity", mapBySource, ViceCityWarService.instance.getViceCityEffectMap(userInfo));
            addToMap("academy", mapBySource, AcademyTechService.instance.getTechEffectMap(userInfo));
            addToMap("vehicle", mapBySource, VehicleTechService.instance.getTechEffectMap(userInfo));
            addToMap("building", mapBySource, getBuildingEffectMap(userInfo));
            addToMap("citybuff", mapBySource, CityBuffService.instance.getTechEffectMap(userInfo));
            addToMap("userTech", mapBySource, UserTechService.instance.getTechEffectMap(userInfo));
            if (userInfo.hasAlliance()) {
                addToMap("allianceTech", mapBySource, AllianceTechService.instance.getTechEffectMap(userInfo.getAllianceId()));
                addToMap("allianceBuildingEffect", mapBySource, AllianceBuildingService.instance.getEffect(userInfo.getAllianceId()));
                addToMap("buffBuilding", mapBySource, AllianceService.instance.getBuffBuildingEffectMap(userInfo));
                addToMap("allianceSkill", mapBySource, AllianceSkillService.instance.getTechEffectMap(userInfo));
                addToMap("allianceBuff", mapBySource, AllianceBuffService.instance.getTechEffectMap(userInfo));
                addToMap("crossBuff", mapBySource, CrossUserEffectService.instance.getCrossAllianceBuff(userInfo.getAllianceId()));
            }
            addToMap("vip", mapBySource, UserVipService.instance.getTechEffectMap(userInfo));
            addToMap("skill", mapBySource, SkillService.instance.getTechEffectMap(userInfo));
            addToMap("kingdom", mapBySource, KingdomService.instance.getTechEffectMap(userInfo));

            addToMap("badge", mapBySource, UserBadgeBuffService.instance.getTechEffectMap(userInfo));

            addToMap("cityChief", mapBySource, ViceCityWarService.instance.getCityChiefEffectMap(userInfo));
            addToMap("fadeCard", mapBySource, FadeCardService.instance.getTechEffectMap(userInfo));

            addToMap("monthCard", mapBySource, MonthCardService.instance.getTechEffectMap(userInfo));
            addToMap("uraniumCard", mapBySource, UraniumCardService.instance.getTechEffectMap(userInfo));
            addToMap("equip", mapBySource, EquipService.instance.getTechEffectMap(userInfo));
            addToMap("alliBattleTech", mapBySource, AlliBattleTechService.instance.getTechEffectMapSpecial(userInfo));
            addToMap("heroActiveSkill", mapBySource, HeroService.instance.getFinalSkillEffectMap(userInfo));
            
            addToMap("ZombiePet", mapBySource, ZombiePetService.instance.getZombiePetAllEffects(userInfo));
            addToMap("titan", mapBySource, TitanService.instance.getTitanEffects(userInfo));
            addToMap("titanSkin", mapBySource, TitanService.instance.getTitanSkinEffects(userInfo));
            addToMap("titanSkinStars", mapBySource, TitanService.instance.getTitanSkinStarEffects(userInfo));
            addToMap("armamentSkills",mapBySource, ArmamentService.instance.getSkillEffects(userInfo));
            addToMap("armamentAchievements", mapBySource, ArmamentService.instance.getAchievementsEffects(userInfo));
            addToMap("decorate", mapBySource, DecorateService.instance.getDecorateEffect(userInfo));
            addToMap("kingdomBuff", mapBySource, KingdomBuffService.instance.getTechEffectMap(KingdomBuffService.instance.findAllBuff(userInfo.getId())));
            addToMap("batch3P1", mapBySource, com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.instance.getStage2Effects(userInfo));
        }
        return mapBySource;

    }

    private void addToMap(String name, Map<String, Map<Integer, Integer>> mapBySource, Map<Integer, Integer> effectMap) {
        if (effectMap != null && effectMap.size() > 0) {
            mapBySource.put(name, effectMap);
        }
    }

    public Map<Integer, Integer> getUserEffectMapNew(UserInfo userInfo) {
        return getUserEffectMapNew(userInfo, false);
    }

    public Map<Integer, Integer> getUserEffectMapNew(UserInfo userInfo, boolean showLog) {
        Map<String, Map<Integer, Integer>> mapBySource = getUserEffectMapBySource(userInfo);
        if (showLog) {
            LoggerService.debug("CityService getUserEffectMapNew User {} Effect {}", userInfo.getId(), mapBySource.toString());
            Set<Integer> gidSets = new HashSet<Integer>();
            for (Map<Integer, Integer> effectMap : mapBySource.values()) {
                gidSets.addAll(effectMap.keySet());
            }
            Map<Integer, Map<String, Integer>> sourceMap = Maps.newHashMap();
            for (Integer gid : gidSets) {
                Map<String, Integer> map = Maps.newHashMap();
                for (Entry<String, Map<Integer, Integer>> sourceEntry : mapBySource.entrySet()) {
                    if (sourceEntry.getValue().containsKey(gid)) {
                        map.put(sourceEntry.getKey(), sourceEntry.getValue().get(gid));
                    }
                }
                sourceMap.put(gid, map);
            }
            LoggerService.debug("CityService getUserEffectMapNew User {} Effect {}", userInfo.getId(), sourceMap.toString());
        }
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (Map<Integer, Integer> partMap : mapBySource.values()) {
            for (Entry<Integer, Integer> entry: partMap.entrySet()) {
                GameUtility.addAnyValue(map, entry.getKey(), entry.getValue());
            }
        }

        List<Integer> removeKeys = Lists.newArrayList();
        for (Integer effectId : map.keySet()) {
            if (IdEnum.tryGet(TechEffectType.class, effectId) == null) {
                removeKeys.add(effectId);
            }
        }
        for (Integer key : removeKeys) {
            map.remove(key);
        }
        return map;
    }

    //最老的效果Map实现，已经要被废弃
    @Deprecated
    public Map<Integer, Integer> getUserEffectMap(UserInfo userInfo) {
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
        if (userInfo != null) {
            Map<Integer, Integer> heroOfficerMap = HeroService.instance.getHeroOfficerEffect(userInfo);
            Map<Integer, Integer> prosperMap = RefugeeService.instance.getProsperEffect(userInfo);
            Map<Integer, Integer> allianceBuildingEffectMap = AllianceBuildingService.instance.getEffect(userInfo.getAllianceId());
            Map<Integer, Integer> worldStageEffectMap = WorldStageService.instance.getWorldStageEffect();
            Map<Integer, Integer> buffBuildingEffectMap = AllianceService.instance.getBuffBuildingEffectMap(userInfo);
            Map<Integer, Integer> viceCityEffectMap = ViceCityWarService.instance.getViceCityEffectMap(userInfo);
            MonthCardInfo monthInfo = PaymentService.instance.getMonthCardInfo(userInfo.getId());
            for (TechEffectType type : TechEffectType.values()) {
                int value = AcademyTechService.instance.getTechEffectValue(userInfo, type);
                value += VehicleTechService.instance.getTechEffectValue(userInfo, type);
                value += getBuildingEffectValue(userInfo, type);
                value += CityBuffService.instance.getTechEffectValue(userInfo, type);
                value += UserTechService.instance.getTechEffectValue(userInfo, type);
                value += AllianceTechService.instance.getTechEffectValue(userInfo, type);
                value += UserVipService.instance.getTechEffectValue(userInfo, type);
                value += SkillService.instance.getTechEffectValue(userInfo, type);
                value += KingdomService.instance.getTechEffectValue(userInfo, type);
                value += AllianceSkillService.instance.getTechEffectValue(userInfo, type);
                value += UserBadgeBuffService.instance.getTechEffectValue(userInfo, type);
                //value += PetService.instance.getTechEffectValue(userInfo, type);
                value += ViceCityWarService.instance.getCityChiefEffectValue(userInfo, type);
//                value += NpcService.instance.getBuffBuildingEffectValue(userInfo, type);
                value += FadeCardService.instance.getTechEffectValue(userInfo, type);
                value += MonthCardService.instance.getTechEffectValue(userInfo, type, monthInfo);
                value += EquipService.instance.getTechEffectValue(userInfo, type);
                
                if(type == TechEffectType.battleAtt){
                    value += AlliBattleTechService.instance.getTechEffectValue(userInfo, TechEffectType.battleAtt);
                }
                if(type == TechEffectType.battleHp){
                    value += AlliBattleTechService.instance.getTechEffectValue(userInfo, TechEffectType.battleHp);
                }
                if(buffBuildingEffectMap.containsKey(type.id())){
                    value += buffBuildingEffectMap.get(type.id());
                }
                if(viceCityEffectMap.containsKey(type.id())){
                    value += viceCityEffectMap.get(type.id());
                }
                if (heroOfficerMap.containsKey(type.id())) {
                    value += heroOfficerMap.get(type.id());
                }
                if (prosperMap.containsKey(type.id())) {
                    value += prosperMap.get(type.id());
                }
                if (allianceBuildingEffectMap.containsKey(type.id())) {
                    value += allianceBuildingEffectMap.get(type.id());
                }
                if (worldStageEffectMap.containsKey(type.id())) {
                    value += worldStageEffectMap.get(type.id());
                }
                effects.put(type.getId(), value);
            }
        }
        return effects;
    }

    public void refreshUserEffects(UserInfo userInfo) {
        this.refreshUserEffects(userInfo, false);
    }

    public void refreshUserEffects(UserInfo userInfo, boolean showLog) {
        Map<Integer, Integer> effects = refreshUserEffectsOnly(userInfo, showLog);
        CommonResponse.getUpdate(userInfo.getId()).techEffects = GameUtility.convertMapToIntList(effects);
    }

    public Map<Integer, Integer> refreshUserEffectsOnly(UserInfo userInfo) {
        return this.refreshUserEffectsOnly(userInfo, false);
    }

    public Map<Integer, Integer> refreshUserEffectsOnly(UserInfo userInfo, boolean showLog) {
        Map<Integer, Integer> effects = getUserEffectMapNew(userInfo, showLog);
        if (userInfo != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userInfo.getId());
            Map<Integer, Integer> oldEffects = worldUser.getTechEffects();
            worldUser.setTechEffects(effects);
            worldUser.update();
            if (!isSameMap(effects, oldEffects)) {
                if (userInfo.isCrossWarJumpedOutUser()) {
                    ScheduleEventManager.instance.submit(new STWarSyncWorldUserEvent(userInfo.getId()));
                }
                if (worldUser.getCityLevel()>=28 && oldEffects != null) {
                    String contextName = RequestContext.getCurrentContextName();
                    if (contextName != null) {
                        Map<Integer, Integer> diffMap = computeDiffMap(effects, oldEffects);
                        LoggerService.debug("refresh user effect value change!user={}, contextName={}, cityLevel={}, diffCount={}, diffMap={}",
                                userInfo.getId(), contextName, worldUser.getCityLevel(), diffMap.size(), diffMap.toString());
                    }
                }
            }
            //        if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(userInfo.getId())) {
            //            if (!isSameMap(effects, oldEffects)) {
            //                ScheduleEventManager.instance.submit(new RefreshCrossMineUserEffectEvent(userInfo.getId()));
            //            }
            //        }
        }
        return effects;
    }

    private Map<Integer, Integer> computeDiffMap(Map<Integer, Integer> effects, Map<Integer, Integer> oldEffects) {
        Map<Integer, Integer> diffMap =new TreeMap<>();
        effects.forEach((k,v)->{
            int oldValue = oldEffects.getOrDefault(k,0);
            if (oldValue != v.intValue()) {
                diffMap.put(k, v.intValue() - oldValue);
            }
        });
        oldEffects.forEach((k,v)->{
            if (!effects.containsKey(k) && v.intValue() != 0) {
                diffMap.put(k, -v);
            }
        });
        return diffMap;
    }

    private boolean isSameMap(Map<Integer, Integer> map1, Map<Integer, Integer> map2) {
        if (map1 == map2) {
            return true;
        } else if (map1 == null || map2 == null) {
            return false;
        } else if (map1.size() != map2.size()) {
            return false;
        }

        for (Entry<Integer, Integer> entry1 : map1.entrySet()) {
            if (!map2.containsKey(entry1.getKey())) {
                return false;
            } else if (!entry1.getValue().equals(map2.get(entry1.getKey()))) {
                return false;
            }
        }
        return true;
    }

    public int getBuildingEffectValue(UserInfo userInfo, TechEffectType effectType) {
        List<Building> list = this.getBuildings(userInfo);
        return BuildingConfManager.getInstance().getBuildingEffect(list, effectType);
    }

    public Map<Integer, Integer> getBuildingEffectMap(UserInfo userInfo) {
        List<Building> list = this.getBuildings(userInfo);
        return BuildingConfManager.getInstance().getBuildingEffectMap(list);
    }

    /**
     * 每个资源建筑单独计算,然后相加
     */
    public List<Integer> getUserResProduceInfo(UserInfo user) {
        List<Integer> result = new ArrayList<Integer>();
        GlobalType[] types = new GlobalType[] { GlobalType.food, GlobalType.iron, GlobalType.rareEarth, GlobalType.oil };

        for (GlobalType type : types) {
            // String prefix = "effect" +
            // GameUtility.setFirstCharToUpperCase(type.name());
            String prefix = type.name();
            TechEffectType amountAddType = TechEffectType.valueOf(prefix + "Production");
            TechEffectType percentAddType = TechEffectType.valueOf(prefix + "ProductionPercent");
            int amountAddValue = getUserEffectValue(user, amountAddType);
            float percentAddValue = getUserEffectValue(user, percentAddType);
            percentAddValue += CityService.instance.getUserEffectValue(user, TechEffectType.resProductionRate);
            percentAddValue /= ConstantConfig.base_percent_value;
            int addValue = (int) (amountAddValue * percentAddValue);
            result.add(type.getId());
            result.add(amountAddValue);
            result.add(addValue);
        }
        return result;
    }

    public int getGetResBuildTotalEffect(long userId, GlobalType resBuildType) {
        int total = 0;
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<Building> builds = this.getBuildings(userId);
        for (Building building : builds) {
            if (building.getGid() == resBuildType.id()) {
                GlobalType buildingType = GlobalType.get(building.getGid());
                GlobalType productionType = GlobalType.getResourceTypeByBuildingType(buildingType);
                String prefix = productionType.name();
                TechEffectType amountAddType = TechEffectType.valueOf(prefix + "Production");
                TechEffectType percentAddType = TechEffectType.valueOf(prefix + "ProductionPercent");
                int amountAddValue = BuildingConfManager.getInstance().getBuildingEffect(building, amountAddType);

                int percentAddValue = CityService.instance.getUserEffectValue(user, percentAddType);
                percentAddValue += CityService.instance.getUserEffectValue(user, TechEffectType.resProductionRate);

                total += (int) (amountAddValue * (1.0 + percentAddValue / ConstantConfig.base_percent_value));
            }
        }
        return total;
    }

    public Map<Integer, Long> getAllUnharvestRes(UserInfo userInfo) {
        Map<Integer, Long> res = Maps.newHashMap();
        res.put(GlobalType.oil.id(), 0l);
        res.put(GlobalType.food.id(), 0l);
        res.put(GlobalType.rareEarth.id(), 0l);
        res.put(GlobalType.iron.id(), 0l);
        List<Building> list = CityService.instance.getBuildings(userInfo);
        for (Building building : list) {
            if (GlobalType.isCityResourceBuilding(building.getGid())) {
                GlobalType buildingType = GlobalType.get(building.getGid());
                GlobalType resourceType = GlobalType.getResourceTypeByBuildingType(buildingType);
                long resourceCount = res.containsKey(resourceType.id()) ? res.get(resourceType.id()) : 0;
                resourceCount += getResourceOfResourceBuilding(userInfo, building);
                res.put(resourceType.id(), resourceCount);
            }
        }
        return res;
    }

    public void refreshUpkeep(UserInfo user) {

    }

    public Map<Integer, Long> getUserResources(UserInfo user) {
        Map<Integer, Long> res = new HashMap<Integer, Long>();
        res.put(GlobalType.food.getId(), user.getTotalRes(GlobalType.food));
        res.put(GlobalType.oil.getId(), user.getTotalRes(GlobalType.oil));
        res.put(GlobalType.rareEarth.getId(), user.getTotalRes(GlobalType.rareEarth));
        res.put(GlobalType.iron.getId(), user.getTotalRes(GlobalType.iron));
        return res;
    }

    public int getUserFood(UserInfo user) {
        refreshUpkeep(user);
        return user.getFood();
    }

    public Map<Integer, Long> getAllRes(UserInfo userInfo) {
        Map<Integer, Long> userRes = getUserResources(userInfo);
        Map<Integer, Long> res = GameUtility.addIntLongMap(userRes, getAllUnharvestRes(userInfo));
        return res;
    }

    public Map<Integer, Long> robResource(UserInfo userInfo, int load) {
        Map<Integer, Long> allRes = this.getAllRes(userInfo);
        Map<Integer, Long> robRes = Maps.newHashMap();
        long totalLoad = 0;
        for (Integer gid : allRes.keySet()) {
            Long value = allRes.get(gid);
            totalLoad += value * FarmPointConfManager.getInstance().getResourceLoadRate(gid);
        }

        for (Entry<Integer, Long> entry : allRes.entrySet()) {
            double robRate = Math.min(1, ((double) load) / totalLoad);
            long count = (long) (entry.getValue() * robRate);
            if (count < 0) {
                throw RPCExceptions.unknow();
            }
            robRes.put(entry.getKey(), count);
        }

        List<Building> list = CityService.instance.getBuildings(userInfo);
        Map<Integer, Long> protectRes = getStoreProtectRes(userInfo);
        Map<Integer, Long> userRes = getUserResources(userInfo);

        for (Integer resourceGid : robRes.keySet()) {
        	Long robCount = robRes.get(resourceGid);
        	Long robbedCount = 0l;
            for (Building building : list) {
                if (GlobalType.isCityResourceBuilding(building.getGid())) {
                    GlobalType buildingType = GlobalType.get(building.getGid());
                    GlobalType resourceType = GlobalType.getResourceTypeByBuildingType(buildingType);
                    if (resourceType.id() == resourceGid) {
                        int count = getResourceOfResourceBuilding(userInfo, building);
                        setResourceOfResouceBuilding(userInfo, building, (int)Math.max(0, count - robCount));
                        robbedCount += count - Math.max(0, count - robCount);
                        robCount = Math.max(0, robCount - count);
                        if (robCount == 0) {
                            break;
                        }
                    }
                }
            }
            if (robCount >= 0) {
                long protectCount = protectRes.get(resourceGid);
                long leftCount = Math.max(0, userRes.get(resourceGid) - protectCount);
                robbedCount += Math.min(leftCount, robCount);
                RewardService.getInstance().pay(userInfo, resourceGid, (int)Math.min(leftCount, robCount));
            }
            robRes.put(resourceGid, robbedCount);
        }

        return robRes;
    }

    public void refreshStamina(UserInfo user) {
        refreshStamina(user, false);
    }

    public void refreshStamina(UserInfo user, boolean refreshStamina) {
        float addSpeed = CityService.instance.getUserEffectValue(user, TechEffectType.staminaAddSpeed) / ConstantConfig.base_percent_value;
        int recoverCD = (int) (GlobalConf.instance.getStaminaRecoverCD() / (1 + addSpeed));
        int count = (Time.nowInt() - user.getLastUpdateStaminaTime()) / recoverCD;
        if (count > 0) {
            if (user.getStamina() >= GlobalConf.instance.getInitStamina()) {
                user.setLastUpdateStaminaTime(Time.nowInt());
                AccountService.instance.update(user);
            } else {
                count = Math.min(count, GlobalConf.instance.getInitStamina() - user.getStamina());
                RewardService.getInstance().giveReward(user, GlobalType.stamina.getId(), count, 0, refreshStamina);
            }
        }
    }

    public void finishBuildingDemolish(long uid, long bid) {
        UserInfo user = AccountService.instance.getUserInfo(uid);
        Building building = this.getBuildingById(user, bid);
        if (building.getTimeLeft() > BuildingOperator.fault_torlent_time) {
            FinishBuildingEvent event = new FinishBuildingEvent(building.getUserId(), building.getId(), building.getFinishTime(), building.getStatus());
            ScheduleEventManager.instance.submit(event);
        }

        // 拆除建筑时,返还材料
        List<Reward> levelUpCost = Lists.newArrayList();
        if (building.getHistoryFlag() == 1) {
            levelUpCost.addAll(RewardUtil.fromList(building.getHistoryCost()));
        } else {
            BuildingConf buildConf = BuildingConfManager.getInstance().getBuildingConfByGid(building.getGid());
            for (BuildingLevelConf lvlConf : buildConf.getLevelConfs()) {
                if (lvlConf.getBuildLv() <= building.getLevel()) {
                    levelUpCost.addAll(lvlConf.getBuildCost());
                    if (lvlConf.getBuildCostItem() != null)
                        levelUpCost.addAll(lvlConf.getBuildCostItem());
                }
            }
            levelUpCost = RewardUtil.combineById(levelUpCost);
        }
        float off = ConfUtil.getCostOff(GlobalConf.instance.getReturnOfResources());
        levelUpCost = RewardUtil.combineById(levelUpCost);
        List<Reward> returnRes = RewardService.getInstance().getReturnRewardByOff(levelUpCost, off);
        RewardService.getInstance().giveRewards(user, returnRes);

        CityService.instance.delete(building);
        UserStatisticService.instance.refreshBuilding(user);
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);

        int oldRefugeeMaxCount = CityService.instance.getUserEffectValue(user, TechEffectType.refugeeCount);
        CityService.instance.refreshUserEffects(user);
        int newRefugeeMaxCount = CityService.instance.getUserEffectValue(user, TechEffectType.refugeeCount);
        if (oldRefugeeMaxCount != newRefugeeMaxCount) {
            RefugeeService.instance.checkRefugeeLimit(user);
        }
    }

    public void subCityLevel(int level) {
        cityLevelMap.computeIfAbsent(level, k -> new AtomicInteger()).decrementAndGet();
    }

    public void addCityLevel(int level) {
        cityLevelMap.computeIfAbsent(level, k -> new AtomicInteger()).incrementAndGet();
    }

    public int getCityLevelCount(int level) {
        int count = 0;
        for (Entry<Integer, AtomicInteger> entry : cityLevelMap.entrySet()) {
            if (entry.getKey() >= level) {
                count += entry.getValue().get();
            }
        }
        return count;
    }

    public void speedUpRedFarmWithMonthCard(long userId) {
        try {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null) {
                Building build = this.getBuilding(user, GlobalType.cityRedFarm.id());
                if (build != null && build.getStatus() == BuildingStatus.producing) {
                    int leftTime = build.getFinishTime() - Time.nowInt();
                    leftTime = (int) (leftTime * (((float) GlobalConf.instance.getRedFarmProductionSpeedRate()) / 100));
                    this.speedUpBuilding(user, build.getId(), leftTime);
                }
            }
        } catch (Exception exp) {
            LoggerService.debug("user " + userId + "  red farm with month card error");
        }
    }

    public int getHospitalLevel(UserInfo user) {
        Building hospital = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());
        return hospital == null ? 0 : hospital.getLevel();
    }

    public void checkAndInitInactiveBuilding(UserInfo user) {
        List<Integer> initBuild3 = GlobalConf.instance.getInitInactiveBuilds();
        for (int x = 0; x < initBuild3.size(); x = x + 3) {
            int gid = initBuild3.get(x);
            int lvl = initBuild3.get(x + 1);
            int pos = initBuild3.get(x + 2);

            Building build = CityService.instance.getBuilding(user, gid);
            if (build != null)
                continue;

            build = new Building();
            build.setGid(gid);
            build.setUserId(user.getId());
            build.setLevel(lvl);
            build.setStatus(GameEnums.BuildingStatus.inactive);
            build.setFinishTime(Time.nowInt());
            build.setBuildPosition(pos);
            build.setBuildQueue(BuildQueueType.None);
            storageManager.create(build);
        }

        WorldUserManager.getInstance().refreshUser(user.getId());
    }
    
    public void createUserMainCityLevelTime(long userId,int level, int time){
        MainCityLevelTime mainCityLevelTime = new MainCityLevelTime();
        mainCityLevelTime.setUserId(userId);
        mainCityLevelTime.setLevel(level);
        mainCityLevelTime.setFinishTime(time);
        
        storageManager.create(mainCityLevelTime);
    }

    public void addBuildTimeLeftLog(Building building, String desc) {
        try {
            RewardLog log = new RewardLog(building.getGid(), building.getLevel(), 0, String.valueOf(building.getId()), String.valueOf(building.getTimeLeft()), desc);
            log.setLogName("building_timeleft");
            RequestContext.addRewardLog(building.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }

    public List<MainCityLevelTime> findUserMainCityLevel(long userId) {
        return storageManager.query(MainCityLevelTime.class, userId);
    }

    public void moveInnerBuilding(UserInfo user, int oldPos, int newPos) {
        Building oldBuilding = CityService.instance.getBuildingByPos(user, oldPos);
        Assertion.notNull(oldBuilding, RPCErrorType.ErrorDataError, "user %d old pos %d has no building", user.getId(), oldPos);

        BuildingConf oldBuildingConf = BuildingConfManager.getInstance().getBuildingConfByGid(oldBuilding.getGid());
        if (oldBuildingConf == null || !oldBuildingConf.isCanMove()) {
            throw new UnknownException();
        }
        oldBuildingConf.checkPos(newPos);
        Building newBuilding = CityService.instance.getBuildingByPos(user, newPos);
        if (newBuilding != null) {
            BuildingConf newBuildingConf = BuildingConfManager.getInstance().getBuildingConfByGid(newBuilding.getGid());
            if (newBuildingConf == null || !newBuildingConf.isCanMove()) {
                throw new UnknownException();
            }
            newBuilding.setBuildPosition(oldPos);
            CityService.instance.update(newBuilding);
        }

        oldBuilding.setBuildPosition(newPos);
        CityService.instance.update(oldBuilding);
    }

    private void logHospitalCapacityLeft(long userId, int woundedCount, int capaticy, int left) {
        try {
            RewardLog log = new RewardLog(woundedCount, capaticy, left, "hospital_left");
            log.setLogName("FinishBattleEvent");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }
    
    public void syncCitySkinToBattleSvr(long userId, int gid) {
        if (GlobalType.isCitySkin(gid) || GlobalType.isMarchSkin(gid) || GlobalType.isCityDecoration(gid)) {
            LegendWarService.instance.syncCitySkin(userId);
            ExpeditionWarService.instance.syncCitySkin(userId);
            RoyalWarService.instance.syncCitySkin(userId);
        }
    }
    
    public void syncEnterWildMap(long userId) {
        LegendWarService.instance.syncEnterWildMap(userId);
        ExpeditionWarService.instance.syncEnterWildMap(userId);
//        ValleyWarService.instance.SyncFormationBuffList(userId);
        RoyalWarService.instance.syncEnterWildMap(userId);
        SurvivalWarService.instance.syncEnterWildMap(userId);
    }
    
    public Map<Integer, Integer> getSpyUserEffectMapByLevel(UserInfo userInfo,int towerLevel) {
    	Map<Integer, Integer> spyEffectMap = Maps.newHashMap();
    	if(towerLevel >= 26) {
    		spyEffectMap = GameUtility.add(spyEffectMap, AcademyTechService.instance.getTechEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, TitanService.instance.getTitanEffects(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, EquipService.instance.getSpyEquipEffect(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, RefugeeService.instance.getProsperEffect(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, UserVipService.instance.getTechEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, VehicleTechService.instance.getTechEffectMap(userInfo));
    		
    		spyEffectMap = GameUtility.add(spyEffectMap, WorldStageService.instance.getWorldStageEffect());
    		spyEffectMap = GameUtility.add(spyEffectMap, ViceCityWarService.instance.getViceCityEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, getBuildingEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, CityBuffService.instance.getTechEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, KingdomService.instance.getTechEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, UserBadgeBuffService.instance.getTechEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, FadeCardService.instance.getTechEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, MonthCardService.instance.getTechEffectMap(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, AlliBattleTechService.instance.getTechEffectMapSpecial(userInfo));
    		spyEffectMap = GameUtility.add(spyEffectMap, KingdomBuffService.instance.getTechEffectMap(KingdomBuffService.instance.findAllBuff(userInfo.getId())));
    		
    		if (userInfo.hasAlliance()) {
    			spyEffectMap = GameUtility.add(spyEffectMap, AllianceTechService.instance.getTechEffectMap(userInfo.getAllianceId()));
    			spyEffectMap = GameUtility.add(spyEffectMap, AllianceBuildingService.instance.getEffect(userInfo.getAllianceId()));
    			spyEffectMap = GameUtility.add(spyEffectMap, AllianceService.instance.getBuffBuildingEffectMap(userInfo));
    			spyEffectMap = GameUtility.add(spyEffectMap, AllianceSkillService.instance.getTechEffectMap(userInfo));
    			spyEffectMap = GameUtility.add(spyEffectMap, AllianceBuffService.instance.getTechEffectMap(userInfo));
    		}
    	}
    	
    	if(towerLevel >= 29) {
    		spyEffectMap = GameUtility.add(spyEffectMap, HeroService.instance.getSpyHeroOfficerEffect(userInfo));
    	}
    	if(towerLevel >= 30) {
    		spyEffectMap = GameUtility.add(spyEffectMap, UserTechService.instance.getTechEffectMap(userInfo));
    	}
    	if(towerLevel >= 31) {
    		spyEffectMap = GameUtility.add(spyEffectMap, ZombiePetService.instance.getZombiePetAllEffects(userInfo));
    	}
    	if(towerLevel >= 33) {
    		spyEffectMap = GameUtility.add(spyEffectMap, HeroService.instance.getSpyHeroSuperAttributeEffect(userInfo));
    	}
    	if(towerLevel >= 35) {
    		spyEffectMap = GameUtility.add(spyEffectMap, EquipService.instance.getSpyDiamondEffect(userInfo));
            spyEffectMap = GameUtility.add(spyEffectMap, EquipService.instance.getSpyMatrixEffect(userInfo));
    	}
    	return spyEffectMap;
    }
    
    public List<Integer> getBuffList(UserInfo user) {

        List<Integer> buffList = new ArrayList<Integer>();

        List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        List<Integer> buffGidList = new ArrayList<Integer>();
        buffGidList.add(GlobalType.itemAttackPlus.id());
        buffGidList.add(GlobalType.itemAttackPlus2.id());
        buffGidList.add(GlobalType.itemHpPlus.id());
        buffGidList.add(GlobalType.itemHpPlus2.id());
        buffGidList.add(GlobalType.itemExpansionTeam.id());
        buffGidList.add(GlobalType.itemExpansionTeam2.id());
        for (CityBuff buff : effects) {
            if (buffGidList.contains(buff.getGid()) && buff.isTakeEffect()) {
                buffList.add(buff.getGid());
            }
        }

        UserSkill userSkill = SkillService.instance.findSkillByGid(user.getId(), SkillType.ExpansionTeam.id());
        if (userSkill.isInBuff()) {
            buffList.add(userSkill.getGid());
        }
        return buffList;
    }

    public List<ViewChatSkin> getViewChatSkin(UserInfo user) {
        List<CityBuff> effectsList = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        List<ViewChatSkin> viewChatSkinList = Lists.newArrayList();
        Set<Integer> chatSkinSet = GlobalType.getAllChatSkin();
        for (CityBuff buff : effectsList) {
            if (!GlobalType.isChatSkin(buff.getGid())) {
                continue;
            }
            ViewChatSkin view = new ViewChatSkin();
            view.gid = buff.getGid();
            view.unlock = 1;
            view.use = buff.isDefaultSkin() ? 1 : 0;
            view.expireTime = buff.isPermanentSkin() ? -1 : buff.getExpireTimeInt();
            viewChatSkinList.add(view);
            chatSkinSet.remove(Integer.valueOf(buff.getGid()));
        }
        for (Integer gid : chatSkinSet) {
            ViewChatSkin view = new ViewChatSkin();
            view.gid = gid;
            viewChatSkinList.add(view);
        }
        UserIcon userIcon = UserIconService.instance.findUserIcon(user.getId());
        if (userIcon != null) {
            for (ViewChatSkin view : viewChatSkinList) {
                if (userIcon.hasTip(view.gid)) {
                    view.hasTip = true;
                }
            }
        }
        return viewChatSkinList;
    }
}