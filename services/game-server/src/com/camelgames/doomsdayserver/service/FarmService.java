package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.NPC1Reward;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.HighEnergeOreNodeInfo;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserHighEnergeOre;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserTransportLimit;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.FarmPointConf.FarmPointLevelConf;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HighEnergeOreFarmConf;
import com.camelgames.doomsdayserver.configs.ResourceMineManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.schedule.FinishFarmHighEnergeOreEvent;
import com.camelgames.doomsdayserver.schedule.FinishRecoverSuperResourceEvent;
import com.camelgames.doomsdayserver.schedule.RefreshFarmEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MapMineAddActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MapMineExtraActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleResult;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleManager;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.HighEnergeOreNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMapRegion;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class FarmService {
    public static FarmService instance;
    protected GameStorageManager storageManager;
    public static final long MIN_FARM_TIME_IN_MILLS = 5 * Time.Second;

    public FarmService() {
        instance = this;
    }

    public void startFarm(TroopInfo troopInfo) {
        ResourceNode node = (ResourceNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        if (BattleService.instance.isEnemy(troopInfo, node)) {
            throw RPCExceptions.unknow();
        }
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        if (!node.getDefendTroops().containsKey(troopInfo.getId())) {
            if (node.isSuperResourceNode()) {
                FarmService.instance.checkSuperResourceNode(user, node, troopInfo);
            } else if (node.isResourceNode()) {
                if (!node.getDefendTroops().isEmpty()) {
                    LoggerService.error("find error notEmptyNormalFarm! user={}, troopId={}, node x={}, y={}", user.getId(), troopInfo.getId(), node.x(),
                            node.y());
                    TroopService.instance.withdraw(troopInfo);
                    return;
                }

                FarmService.instance.checkNormalResourceNode(user, node);
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorNotFarmNode);
            }
        }

        troopInfo.setResourceload(TroopService.instance.getTroopLoad(troopInfo));
        if (troopInfo.getRefreshFarmTime() > 0) {// 己经开始采集了
            addFarmedResource(troopInfo, node);
        }

        float speed = getFarmSpeed(troopInfo, node);
        troopInfo.setRefreshFarmTime(Time.nowLong());
        troopInfo.setFarmSpeed(speed);
        int needTime = getLeftFarmNeedTime(troopInfo, node);
        troopInfo.setEndFarmTime(troopInfo.getRefreshFarmTime() + needTime);
        troopInfo.setMarchType(MarchType.farm);
        TroopService.instance.update(troopInfo);
        TroopService.instance.addDefencingTroopInNode(troopInfo);
        refresh(node.getId());
    }

    public int getLeftFarmNeedTime(TroopInfo troopInfo, ResourceNode node) {
        int loadRate = FarmPointConfManager.getInstance().getResourceLoadRate(node.getResourceType().id());
        int leftResource = getLeftResource(node);
        int load = FarmPointConfManager.getInstance().getResourceLoad(node.getResourceType().getId(), leftResource);
        int loadLeft = troopInfo.getResourceLoadLeft() - getFarmedResource(troopInfo, node) * loadRate;
        int resLoad = Math.min(load, loadLeft) / loadRate;
        int needTime = (int) ((Math.ceil((resLoad + 1) / troopInfo.getFarmSpeed()) + 5) * Time.Second);
        LoggerService.debug("troop {} leftResource {} load {} loadLeft {} resLoad {} needTime {}", troopInfo.getId(), leftResource, load, loadLeft, resLoad,
                needTime);
        return needTime;
    }

    public void finishFarm(TroopInfo troopInfo, MarchTimeType marchTimeType) {
        MapNodeManager.getInstance().lockUser(troopInfo.getUserId());
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        if (!mapNode.isResourceNode()) {
            LoggerService.debug("finish farm resource node {} not resource node", troopInfo.getToNodeId());
            return;
        }
        ResourceNode node = (ResourceNode) mapNode;
        addFarmedResource(troopInfo, node);

        // 扣税
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(troopInfo.getUserId());
        UserInfo user = AccountService.instance.getUserInfo(worldUser.getId());
        int resourceGid = node.getResourceType().getId();
        int totalRes = troopInfo.getResource(resourceGid);
        float rate = MapMineAddActivityManager.instance.getAddRate(GlobalType.get(resourceGid), (int) (troopInfo.getEndMarchTime() / 1000), Time.nowInt());
        totalRes = (int) (totalRes * (1 + rate));

        List<Reward> activityReward = MapMineExtraActivityManager.instance.getReward(resourceGid, totalRes, (int) (troopInfo.getEndMarchTime() / 1000), Time.nowInt()); // 额外掉落道具

        Map<Long, Float> taxRate = AllianceService.instance.getAllianceTaxRateByNodeId(node.getId(), worldUser.getAllianceId());
        Map<Long, Integer> taxMap = Maps.newHashMap();
        for (Entry<Long, Float> ent : taxRate.entrySet()) {
            int tax = (int) (totalRes * ent.getValue());
            taxMap.put(ent.getKey(), tax);
        }
        for (int tax : taxMap.values()) {
            totalRes -= tax;
        }
        if (totalRes < 0)
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceTaxRateToHigh);

        troopInfo.setResource(resourceGid, totalRes);
        TroopService.instance.update(troopInfo);

        for (Entry<Long, Integer> ent : taxMap.entrySet()) {
            AllianceService.instance.addFarmTax(ent.getKey(), worldUser, resourceGid, ent.getValue());
        }

        Mails.sendFarmResrouceMail(node, troopInfo, taxMap, activityReward);
        sendActivityTaskStatistics(node, troopInfo);
        RewardService.getInstance().giveRewards(user, activityReward);
        ActivityManager.addActivityRewardLog(user.getId(), ActivityManager.common_map_mine_extra_reward_name, activityReward, String.valueOf(resourceGid), String.valueOf(totalRes), String
                .valueOf(rate), String.valueOf(Time.nowInt() - (troopInfo.getEndMarchTime() / 1000)));
        UserTaskService.instance.recordFarmResource(worldUser.getId(), resourceGid, totalRes);
        UserDailyTaskService.instance.recordFarmResource(user, resourceGid, totalRes);
        UserStageTaskService.instance.recordFarmResource(user.getId(), resourceGid, totalRes);
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.GatherResources, totalRes);
        RandomTaskService.instance.recordFarmResource(user.getId(), resourceGid, totalRes);
        UserAchieveService.instance.recordAch(user.getId(), AchieveCate.FarmRes, resourceGid, totalRes, null);
        OpenServerActivityService.instance.recordGatherResourceWoodOrFood(user.getId(), resourceGid, totalRes);
        AllianceMissionService.instance.recordFarmRes(user.getId(), user.getAllianceId(), resourceGid, totalRes);
        UserRealmTaskService.instance.recordFarmRes(user.getId(), resourceGid, totalRes);
        GoldFarmerService.instance.logFarm(user, node.getId(), resourceGid, totalRes);
        UserRealmExciteService.instance.recordFarm(user.getId(), resourceGid, totalRes);
        TroopService.instance.withdraw(troopInfo, marchTimeType);
        if (resourceGid == GlobalType.food.id()) {
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.getFood.id(), totalRes);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.getFood, totalRes);
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.COLLECT_FARM.id(), totalRes);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.COLLECT_FARM.id(), totalRes);
            ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.COLLECT_FARM, totalRes);
        } else if (resourceGid == GlobalType.oil.id()) {
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.getOil.id(), totalRes);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.getOil, totalRes);
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.COLLECT_OIL.id(), totalRes);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.COLLECT_OIL.id(), totalRes);
            ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.COLLECT_OIL, totalRes);
        } else if (resourceGid == GlobalType.rareEarth.id()) {
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.getMineral.id(), totalRes);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.getMineral, totalRes);
        } else if (resourceGid == GlobalType.iron.id()) {
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.getSteel.id(), totalRes);
            EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.getSteel, totalRes);
        }
        if (node.getDefendTroops().isEmpty()) {
            ResourceNodeInfo nodeInfo = this.getResourceNodeInfoByNodeId(node.getId());
            nodeInfo.setNextRefreshTime(0);
            update(nodeInfo);
        }
    }

    public float getResourceNodeFarmSpeed(TroopInfo troopInfo, ResourceNode node) {
        float nodeFarmSpeed = (float) FarmPointConfManager.getInstance().getResourceNodeFarmSpeed(node.getGid(), node.getLevel());
        WorldAlliance alliance = WorldAllianceManager.getInstance().getTroopAlliance(troopInfo);
        if (alliance != null && node.isResourceNode() && !node.isSuperResourceNode()) {
            if (TerritoryManager.instance.isMapNodeInTerritory(node.getId(), alliance.getId())) {
                nodeFarmSpeed *= (1 + GlobalConf.instance.getTerritoryNormalResourceSpeedAdd() / ConstantConfig.base_percent_value);
            }
        }
        return nodeFarmSpeed;
    }

    public float getFarmSpeed(TroopInfo troopInfo, ResourceNode node) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        float nodeFarmSpeed = getResourceNodeFarmSpeed(troopInfo, node) * getFarmSpeedBaseRate(user) * (1 + getFarmSpeedAddRate(troopInfo, node))
                / ConstantConfig.collection_time_scale;
        return nodeFarmSpeed;
    }

    public float getFarmSpeedBaseRate(UserInfo user) {
        float rate = CityService.instance.getUserEffectValue(user, TechEffectType.baseFarmSpeed) / ConstantConfig.base_percent_value;
        return rate != 0f ? rate : 1f;
    }

    public float getFarmSpeedAddRate(TroopInfo troop, ResourceNode node) {
        UserInfo userInfo = AccountService.instance.getUserInfo(troop.getUserId());
        float farmSpeedTech = CityService.instance.getUserEffectValue(userInfo, TechEffectType.farmSpeed) / ConstantConfig.base_percent_value;
        float rate = 0;
        if (node.getResourceType() == GlobalType.mojo || node.getResourceType() == GlobalType.freeMojo) {//黄金采集加速需要去掉道具提供的加成
            rate = farmSpeedTech - CityBuffService.instance.getTechEffectValue(userInfo, TechEffectType.farmSpeed) / ConstantConfig.base_percent_value;
            rate *= 0.5f;
        } else {
            rate = farmSpeedTech;
        }

        TechEffectType resFarmSpeedEffect = null;
        switch (node.getResourceType()) {
        case food:
            resFarmSpeedEffect = TechEffectType.farmFoodSpeed;
            break;
        case oil:
            resFarmSpeedEffect = TechEffectType.farmOilSpeed;
            break;
        case iron:
            resFarmSpeedEffect = TechEffectType.farmIronSpeed;
            break;
        case rareEarth:
            resFarmSpeedEffect = TechEffectType.farmRareEarthSpeed;
            break;
        case mojo:
        case freeMojo:
            resFarmSpeedEffect = TechEffectType.farmMojoSpeed;
            break;
        default:
            throw RPCExceptions.unknow();
        }
        if (resFarmSpeedEffect != null) {
            rate += CityService.instance.getUserEffectValue(userInfo, resFarmSpeedEffect) / ConstantConfig.base_percent_value;
        }
        return rate;
    }

    public void refresh(long nodeId) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        LoggerService.debug("refresh resource node {}", nodeId);

        if (!mapNode.isResourceNode()) {
            LoggerService.debug("refresh resource node {} not resource node", nodeId);
            return;
        }
        
        ResourceNode node = (ResourceNode) mapNode;
        if (node.isInBattle()) {
            LoggerService.debug("refresh resource node {} in battle", nodeId);
            return;
        }
        ResourceNodeInfo nodeInfo = this.getResourceNodeInfoByNodeId(nodeId);
        double nodeFarmSpeed = 0;
        List<TroopInfo> defendTroops = TroopService.instance.getDefendTroopList(node.getId());
        for (TroopInfo troopInfo : defendTroops) {
            if (troopInfo.getTimeLeft() == 0 || getLeftResource(node) == 0) {
                finishFarm(troopInfo, MarchTimeType.Calc);
            } else {
                nodeFarmSpeed += troopInfo.getFarmSpeed();
            }
        }

        int loadRate = FarmPointConfManager.getInstance().getResourceLoadRate(node.getResourceType().id());
        if (getLeftResource(node) * loadRate < 100) {
            node = (ResourceNode) MapNodeManager.getInstance().getMapNodeWrite(nodeId);
            for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                finishFarm(troopInfo, MarchTimeType.Calc);
            }
            if (GlobalType.isSuperResourceNode(nodeInfo.getNodeGid())) {
                startRecover(nodeInfo);
            } else {
                delete(nodeInfo);
                node.delete();
            }
        } else {
            if (!node.getDefendTroops().isEmpty()) {
                long nodeClearTime = (long) (Time.nowLong() + Math.ceil((getLeftResource(node) / nodeFarmSpeed) * Time.Second));
                long nextRefreshTime = 0;
                for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                    if (troopInfo.getEndFarmTime() > nodeClearTime) {
                        troopInfo.setEndFarmTime(nodeClearTime);
                    } else {
                        long troopRefreshFarmTime = troopInfo.getRefreshFarmTime();
                        int needTime = getLeftFarmNeedTime(troopInfo, node);
                        long endFarmTime = Time.nowLong() + needTime;
                        troopInfo.setEndFarmTime(Math.min(endFarmTime, nodeClearTime));
                        LoggerService.debug("{} {} troopRefreshFarmTime {} needTime {} endFarmTime {}  troopInfo.getEndFarmTime {} ", nodeId, troopInfo.getId(),
                                new Date(troopRefreshFarmTime),
                                needTime, new Date(endFarmTime), new Date(troopInfo.getEndFarmTime()));
                    }
                    TroopService.instance.update(troopInfo);
                    if (nextRefreshTime > troopInfo.getEndFarmTime() || nextRefreshTime == 0) {
                        nextRefreshTime = troopInfo.getEndFarmTime();
                    }
                }
                if (nextRefreshTime != nodeInfo.getNextRefreshTime()) {
                    nodeInfo.setNextRefreshTime(nextRefreshTime);
                    update(nodeInfo);
                    ScheduleEventManager.instance.submit(new RefreshFarmEvent(nodeInfo.getNodeId(), nextRefreshTime));
                }
            } else if (defendTroops.size() > 0 && node.isSuperResourceNode()) { //这个相当于节点还有资源剩余，然后所有的部队都结束采集
                int nodeLeftResourceLoad = getLeftResource(node) * loadRate;
                for (TroopInfo troopInfo : defendTroops) {
                    if (troopInfo.getResourceLoadLeft() > 0) {
                        LoggerService.debug(
                                "refresh resource node, troop leave node with resourceLoadLeft!node={}, nodeLeftResourceLoad={}, troop={}, troopResouceLeft={}, troopMaxResourceLoad={}, endFarmTime={}, farmSpeed={}",
                                node.getId(), nodeLeftResourceLoad, troopInfo.getId(), troopInfo.getResourceLoadLeft(), troopInfo.getResourceload(),
                                troopInfo.getEndFarmTime(), troopInfo.getFarmSpeed());
                    }
                }
            }

        }
    }

    public void startRecover(ResourceNodeInfo nodeInfo) {
        ResourceNode node = (ResourceNode) MapNodeManager.getInstance().getMapNodeWrite(nodeInfo.getNodeId());
        FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(nodeInfo.getNodeGid(), nodeInfo.getResourceLevel());
        nodeInfo.setRecoverTime(Time.nowInt() + conf.getLimitTime());
        update(nodeInfo);
        node.startRecovering();
        node.update();
        ScheduleEventManager.instance.submit(new FinishRecoverSuperResourceEvent(node.getId(), (int) (conf.getLimitTime() * Time.Second)));
    }

    public void addFarmedResource(TroopInfo troopInfo, ResourceNode node) {
        int farmRes = (int) (troopInfo.getFarmSpeed() * ((Time.nowLong() - troopInfo.getRefreshFarmTime()) / 1000f));
        if (farmRes > 0) {
            int loadRate = FarmPointConfManager.getInstance().getResourceLoadRate(node.getResourceType().id());
            int load = loadRate * farmRes;
            farmRes = Math.max(0, Math.min(troopInfo.getResourceLoadLeft(), load)) / loadRate;
            ResourceNodeInfo nodeInfo = this.getResourceNodeInfoByNodeId(node.getId());
            farmRes = nodeInfo.farmResource(farmRes);
            if (nodeInfo.getLeftResource() == 1) { // 剩一点的问题，不知道啥原因，先处理了，加Log再跟踪
                nodeInfo.farmResource(1);
                farmRes = farmRes + 1;
                LoggerService.debug("farm 1 point left, speed {}, now {}, refresh farm time {} end farm time {}", troopInfo.getFarmSpeed(), Time.nowLong(), troopInfo.getRefreshFarmTime(), troopInfo
                        .getEndFarmTime());
            }
            this.update(nodeInfo);
            int resourceGid = node.getResourceType().getId();
            int resourceCount = troopInfo.getResource(resourceGid);
            troopInfo.setRefreshFarmTime(Time.nowLong());
            troopInfo.setResource(resourceGid, resourceCount + farmRes);
            TroopService.instance.update(troopInfo);
        }
    }

    public int getFarmedResource(TroopInfo troopInfo, ResourceNode node) {
        int farmRes = 0;
        if (troopInfo.getRefreshFarmTime() > 0) {
            farmRes = (int) (troopInfo.getFarmSpeed() * ((Time.nowLong() - troopInfo.getRefreshFarmTime()) / 1000f));
        }
        int loadRate = FarmPointConfManager.getInstance().getResourceLoadRate(node.getResourceType().id());
        int load = loadRate * farmRes;
        farmRes = Math.min(troopInfo.getResourceLoadLeft(), load) / loadRate;
        ResourceNodeInfo nodeInfo = this.getResourceNodeInfoByNodeId(node.getId());
        int leftResource = nodeInfo.getLeftResource();
        farmRes = Math.max(0, Math.min(leftResource, farmRes));
        return farmRes;
    }

    public int getFarmedResource(TroopInfo troopInfo) {
        ResourceNode node = (ResourceNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        int farmRes = getFarmedResource(troopInfo, node);
        int resourceGid = node.getResourceType().getId();
        int resourceCount = troopInfo.getResource(resourceGid);
        return resourceCount + farmRes;
    }

    public int getLeftResource(ResourceNode node) {
        int farmed = 0;
        for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
            farmed += getFarmedResource(troopInfo, node);
        }
        ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(node.getId());
        Assertion.notNull(nodeInfo, RPCErrorType.ErrorDataError, "node info %d is null", node.getId());
        return Math.max(0, nodeInfo.getLeftResource() - farmed);
    }

    private void sendActivityTaskStatistics(ResourceNode node, TroopInfo troopInfo) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        int gid = node.getResourceType().getId();
        int total = troopInfo.getResource(gid);
        CycleGroupRankActManager.instance.recordCollectResource(user, gid, total);
        SuperCycleManager.instance.recordFarm(user, gid, total);
    }

    public void checkSuperResourceNode(UserInfo user, ResourceNode mapNode, TroopInfo arrivedTroop) {
        if (!BattleService.instance.isEnemy(user, mapNode)) {
            if (!user.hasAlliance() || !TerritoryManager.instance.isMapNodeInTerritory(mapNode.getId(), user.getAllianceId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorSuperFarmNotInAllianceTerritory);
            }
            FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(mapNode.getGid(), mapNode.getLevel());
            if (mapNode.getDefendTroops().size() >= conf.getLimitUser()) {
                throw RPCExceptions.error(RPCErrorType.ErrorSuperFarmIsFull);
            }
        }
        if (mapNode.isRecovering()) {
            throw RPCExceptions.error(RPCErrorType.ErrorSuperNodeIsRecovering);
        }
        int cityLvl = CityService.instance.getCityLevel(user.getId());
        if (mapNode.getType() == GlobalType.mapAdvanceRareEarthMine && cityLvl < ResourceMineManager.instance.getRareEarthMineUnlockLvl()) {
            throw RPCExceptions.error(RPCErrorType.ErrorCityLevelNotEnoughToFarmIronMine);
        }
        if (mapNode.getType() == GlobalType.mapAdvanceIronMine && cityLvl < ResourceMineManager.instance.getIronMineUnlockLvl()) {
            throw RPCExceptions.error(RPCErrorType.ErrorCityLevelNotEnoughToFarmStoneMine);
        }

        List<TroopInfo> troopInfoList = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfoList) {
            if (arrivedTroop != null && arrivedTroop.getId() == troopInfo.getId()) {
                continue;
            }
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
            if (node.isSuperResourceNode() && node.getId() == mapNode.getId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorExistTroopInSuperFarm);
            }
        }
    }

    public void checkNormalResourceNode(UserInfo user, ResourceNode mapNode) {
        //        if (!mapNode.getDefendTroops().isEmpty()) {
        //            throw RPCExceptions.error(RPCErrorType.ErrorNotEmptyNormalFarm);
        //        }
        checkNormalResourceNodeLevelLimit(user, mapNode);
    }

    public void checkNormalResourceNodeLevelLimit(UserInfo user, ResourceNode mapNode) {
        int cityLvl = CityService.instance.getCityLevel(user.getId());
        if (mapNode.getType() == GlobalType.mapRareEarthMine && cityLvl < ResourceMineManager.instance.getRareEarthMineUnlockLvl()) {
            throw RPCExceptions.error(RPCErrorType.ErrorCityLevelNotEnoughToFarmIronMine);
        }
        if (mapNode.getType() == GlobalType.mapIronMine && cityLvl < ResourceMineManager.instance.getIronMineUnlockLvl()) {
            throw RPCExceptions.error(RPCErrorType.ErrorCityLevelNotEnoughToFarmStoneMine);
        }
    }

    public void finishTransport(TroopInfo troopInfo, UserInfo destination) {
        UserInfo troopUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
        UserDailyTaskService.instance.record(troopUser, DailyTaskType.TransportResource, troopInfo.getAllResource());
//        UserTaskService.instance.recordTransportResource(troopUser.getId(), 1);
        int timesRemaining = TroopService.instance.transportTimesRemaining(destination, true);
        if (timesRemaining <= 0) {
            TroopService.instance.withdraw(troopInfo);
            //LoggerService.debug("ASSIST finishTransport failed. type: {} user {} times {} target user {} times {}", troopInfo.getMarchType(), troopUser.getId(), UserDailyTransport.getAssistCount(), destination.getId(), UserDailyTransport.getAssistMeCount());
            return;
        }
        // 提前改状态，否则会因为giveReward延迟出现错误
        troopInfo.setTransportSucc(true);
        UserTransportLimit targetUserTransportLimit = TroopService.instance.getUserTransportLimit(destination.getId());
        // 运输结束 运输成功的 记录目标城市的次数
        targetUserTransportLimit.setAssistMeCount(targetUserTransportLimit.getAssistMeCount() + 1);
        TroopService.instance.update(targetUserTransportLimit);
        LoggerService.debug("ASSIST finishTransport. type: {} user {} times {} target user {} times {}", troopInfo.getMarchType(), troopUser.getId(), targetUserTransportLimit.getAssistCount(), destination.getId(), targetUserTransportLimit.getAssistMeCount());
        // 给目的地城主资源
        RewardService.getInstance().giveReward(destination, troopInfo.getResources());

        Mails.sendTransportResourceMail(destination, troopInfo.getUserId(), troopInfo.getResources());
        CheaterService.instance.addTransferResLog(troopInfo.getUserId(), destination.getId(), "transport", troopInfo.getResources());

        troopInfo.clearResource();
        TroopService.instance.update(troopInfo);
        TroopService.instance.withdraw(troopInfo);
    }

    // public int robFarmTroops(TroopInfo attackTroopInfo, MapNode
    // resourceMapNode) {
    // if (!resourceMapNode.isResourceNode()) {
    // throw RPCExceptions.unknow();
    // }
    // int load = attackTroopInfo.getTroopLoad();
    // int leftLoad = load;
    // for (long troopId : resourceMapNode.getDefenceTroops().keySet()) {
    // long userId = resourceMapNode.getDefenceTroops().get(troopId);
    // TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId,
    // troopId);
    // FarmService.instance.工大FarmedResource(troopInfo, (ResourceNode)
    // resourceMapNode);
    // leftLoad -= troopInfo.getAllResource();
    // if (leftLoad < 0) {
    // leftLoad = 0;
    // break;
    // }
    // }
    // return load - leftLoad;
    // }

    public ResourceNodeInfo getResourceNodeInfoByNodeId(long nodeId) {
        List<ResourceNodeInfo> list = storageManager.query(ResourceNodeInfo.class, nodeId);
        if (list.size() == 0) {
            return null;
        } else {
            return list.get(0);
        }
    }

    public ResourceNodeInfo create(ResourceNodeInfo resInfo) {
        storageManager.create(resInfo);
        return resInfo;
    }

    public void update(ResourceNodeInfo resInfo) {
        storageManager.update(resInfo);
    }

    public void delete(ResourceNodeInfo resInfo) {
        storageManager.delete(resInfo);
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ResourceNodeInfo createResourceNodeInfo(long nodeId, int gid, int level) {
        ResourceNodeInfo resInfo = new ResourceNodeInfo();
        resInfo.setNodeId(nodeId);
        resInfo.setNodeGid(gid);
        resInfo.setResourceLevel(level);
        resInfo.setRecoverTime(0);
        resInfo.setFarmedResource(0);
        resInfo.setCreateTime(Time.nowLong());
        return this.create(resInfo);
    }

    public HighEnergeOreNodeInfo create(HighEnergeOreNodeInfo resInfo) {
        storageManager.create(resInfo);
        return resInfo;
    }

    public void delete(HighEnergeOreNodeInfo resInfo) {
        storageManager.delete(resInfo);
    }

    public HighEnergeOreNodeInfo createHighEnergeOreInfo(long nodeId) {
        HighEnergeOreNodeInfo nodeInfo = new HighEnergeOreNodeInfo();
        nodeInfo.setCreateTime(Time.nowLong());
        nodeInfo.setNodeId(nodeId);
        return this.create(nodeInfo);
    }

    public void onRefreshFarmFailed(long nodeId) {
        ResourceNode node = (ResourceNode) MapNodeManager.getInstance().getMapNodeRead(nodeId);
        for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
            TroopService.instance.withdraw(troopInfo);
        }
    }

    public void recoverSuperResourceNode(long nodeId) {
        ResourceNode node = (ResourceNode) MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        ResourceNodeInfo nodeInfo = this.getResourceNodeInfoByNodeId(nodeId);
        LoggerService.debug("start recover superResourceNode id={}, recovering={}", nodeId, node.isRecovering());
        if (node.isRecovering()) {
            Reward newNode = getRandomSuperResourceNode(nodeId);
            if (newNode == null) {
                return;
            }
            node.recover(newNode.getId(), newNode.getLevel());
            node.update();
            nodeInfo.setRecoverTime(0);
            nodeInfo.setCreateTime(Time.nowLong());
            nodeInfo.setFarmedResource(0);
            nodeInfo.setNodeGid(newNode.getId());
            nodeInfo.setResourceLevel(newNode.getLevel());
            this.update(nodeInfo);
        }
    }

    public void recoverFarm(TroopInfo troopInfo) {
        TroopService.instance.addDefencingTroopInNode(troopInfo);
        ScheduleEventManager.instance.submit(new RefreshFarmEvent(troopInfo.getToNodeId(), troopInfo.getEndFarmTime()));
    }

    public Reward getRandomSuperResourceNode(long nodeId) {
        WorldMapRegion region = WorldMapRegionManager.instance.getWorldMapRegionsByNodeId(nodeId).get(0);
        Reward reward = region.getRandomSuperResourceNode(nodeId);
        return reward;
    }

    public UserHighEnergeOre create(UserHighEnergeOre userHighEnergeOre) {
        storageManager.create(userHighEnergeOre);
        return userHighEnergeOre;
    }

    public void processLogin(UserInfo user) {
        UserHighEnergeOre userHighEnergeOre = getUserHighEnergeOre(user.getId());
        if (userHighEnergeOre == null) {
            userHighEnergeOre = new UserHighEnergeOre();
            userHighEnergeOre.setUserId(user.getId());
            userHighEnergeOre.setOpenLevel(-1);
            create(userHighEnergeOre);
        }
    }

    public void update(UserHighEnergeOre userHighEnergeOre) {
        storageManager.update(userHighEnergeOre);
    }

    public UserHighEnergeOre getUserHighEnergeOre(long userId) {
        return storageManager.getCross(UserHighEnergeOre.class, userId);
    }

    public UserHighEnergeOre getAndRefreshUserHighEnergeOre(long userId) {
        UserHighEnergeOre userHighEnergeOre = getUserHighEnergeOre(userId);
        long now = Time.nowLong();
        if (!GameUtility.isSameDate(userHighEnergeOre.getRefreshTime(), now)) {
            userHighEnergeOre.setFarmTime(0);
            userHighEnergeOre.setRefreshTime(now);
            this.update(userHighEnergeOre);
        }
        return userHighEnergeOre;
    }

    public void unlockHighEnergeOreLevel(MapNode node, TroopInfo troopInfo) {
        Battle battle = BattleService.instance.startBattle(node);
        battle.setFirstAttackerId(troopInfo.getUserId());
        List<BattleTroopData> troopDataList = new ArrayList<BattleTroopData>();
        HighEnergeOreFarmConf conf = ConfigManager.getInstance().getHighEnergeOreFarmList().get(troopInfo.getHighEnergeOreLevel());


        BattleTroopData npcTroopData = NpcService.instance.getNpcTroopData(node, node.getGid(), conf.getSoldiers());
        troopDataList.add(npcTroopData);
        BattleTroopData userTroopData = BattleService.instance.buildBattleTroopData(battle, node, troopInfo);
        troopDataList.add(userTroopData);
        BattleData battleData = battle.getCurrentBattleData();
        battleData.marchingTroops = troopDataList;

        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);

        BattleResult result = BattleResultService.instance.processBattle(battle);
        processUnlockHighEnergeOreResult(result, troopInfo.getUserId(), troopInfo.getHighEnergeOreLevel());
        BattleResultService.instance.sendQuickFightResult(troopInfo.getId(), node, result.isAttackerWin);
        TroopService.instance.withdraw(troopInfo);
    }

    private void processUnlockHighEnergeOreResult(BattleResult result, long userId, int highEnergeOreLevel) {
        MapNode mapNode = result.mapNode;
        boolean isAttackerWin = result.isAttackerWin;
        List<TroopInfo> troops = result.troops;
        Map<Long, Integer> powerLoseMap = result.powerLoseMap;
        Map<Long, Integer> totalPowerMap = result.powerBeforeBattleMap;
        BattleReport battleReport = result.battleReport;
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = result.survivedSoldierMap;
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = result.woundedSoliderMap;
        Map<Long, Map<Integer, Integer>> deathSoliderMap = result.deathSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderMap = result.killSoliderMap;
        Map<Long, NPC1Reward> rewardsMap = Maps.newHashMap();

        Map<Long, Integer> increasePetXpMap = Maps.newHashMap();
        if (isAttackerWin) {
            UserHighEnergeOre userHighEnergeOre = this.getUserHighEnergeOre(userId);
            if (userHighEnergeOre.getOpenLevel() + 1 == highEnergeOreLevel) {
                userHighEnergeOre.setOpenLevel(highEnergeOreLevel);
                this.update(userHighEnergeOre);
                Mails.sendHighEnergeOreMineOpen(userId, highEnergeOreLevel);
            } else {
                LoggerService.error("processUnlockHighEnergeOreResult error! user={} old open level={} newLevel={}", userId, userHighEnergeOre.getOpenLevel(),
                        highEnergeOreLevel);
            }
        }
        Mails.sendPveMail(mapNode, isAttackerWin, troops, rewardsMap, powerLoseMap, totalPowerMap, battleReport, survivedSoldierMap, woundedSoliderMap,
                deathSoliderMap, killSoliderMap, result, increasePetXpMap, highEnergeOreLevel);
    }

    public void startFarmHighEnergeOre(TroopInfo troopInfo) {
        HighEnergeOreNode node = (HighEnergeOreNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        //        if (BattleService.instance.isEnemy(troopInfo, node)) {
        //            throw RPCExceptions.unknow();
        //        }
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        UserHighEnergeOre userHighEnergeOre = this.getAndRefreshUserHighEnergeOre(user.getId());

        HighEnergeOreFarmConf conf = ConfigManager.getInstance().getHighEnergeOreFarmList().get(troopInfo.getHighEnergeOreLevel());
        troopInfo.setResourceload(TroopService.instance.getTroopLoad(troopInfo));
        if (troopInfo.getRefreshFarmTime() > 0) {// 己经开始采集了
            addFarmedHighEnergeOre(troopInfo, conf, userHighEnergeOre);
        }

        float speed = conf.getSpeed() / (float) ConstantConfig.collection_time_scale;

        troopInfo.setRefreshFarmTime(Time.nowLong());
        troopInfo.setFarmSpeed(speed);
        long needTime = getLeftFarmHighEnergeOreNeedTime(troopInfo, userHighEnergeOre) + MIN_FARM_TIME_IN_MILLS;
        troopInfo.setEndFarmTime(troopInfo.getRefreshFarmTime() + needTime);
        troopInfo.setMarchType(MarchType.farmHighEnergeOre);
        TroopService.instance.update(troopInfo);
        TroopService.instance.addDefencingTroopInNode(troopInfo);
        ScheduleEventManager.instance.submit(new FinishFarmHighEnergeOreEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getEndFarmTime()));
    }

    public void recoverFarmHighEnergeOre(TroopInfo troopInfo) {
        TroopService.instance.addDefencingTroopInNode(troopInfo);
        ScheduleEventManager.instance.submit(new FinishFarmHighEnergeOreEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getEndFarmTime()));
    }

    public void finishFarmHighEnergeOre(TroopInfo troopInfo, MarchTimeType marchTimeType) {
        MapNodeManager.getInstance().lockUser(troopInfo.getUserId());
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());

        if (!mapNode.isHighEnergeOreNode()) {
            LoggerService.debug("finish farm high energe ore node {} not resource node", troopInfo.getToNodeId());
            return;
        }
        UserHighEnergeOre userHighEnergeOre = this.getAndRefreshUserHighEnergeOre(troopInfo.getUserId());
        HighEnergeOreFarmConf conf = ConfigManager.getInstance().getHighEnergeOreFarmList().get(troopInfo.getHighEnergeOreLevel());

        addFarmedHighEnergeOre(troopInfo, conf, userHighEnergeOre);
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        UserDailyTaskService.instance.record(user, DailyTaskType.HighEnergeOreFarm, troopInfo.getResource(GlobalType.highEnergeOre.id()));

        Mails.sendFarmResrouceMail(mapNode, troopInfo, new HashMap<Long, Integer>(), new ArrayList<Reward>());
        TroopService.instance.withdraw(troopInfo, marchTimeType);
    }

    public long getLeftFarmHighEnergeOreNeedTime(TroopInfo troopInfo, UserHighEnergeOre userHighEnergeOre) {
        long now = troopInfo.getRefreshFarmTime();
        long tomorrowStartTime = GameUtility.getStartTime(now) + 24L * 3600 * 1000;
        int timeToTomorrow = (int) ((tomorrowStartTime - now) / 1000);
        int todayLeftFarmTime = Math.max(0, GlobalConf.instance.getHighEnergeOreFarmTime() - userHighEnergeOre.getFarmTime());
        int timeLimitLeft = (timeToTomorrow < todayLeftFarmTime) ? timeToTomorrow + GlobalConf.instance.getHighEnergeOreFarmTime() : todayLeftFarmTime;

        int loadLeft = troopInfo.getResourceLoadLeft();
        int resLoad = loadLeft / FarmPointConfManager.getInstance().getResourceLoadRate(GlobalType.highEnergeOre.id());
        int loadLimitLeft = (int) Math.ceil((resLoad + 1) / troopInfo.getFarmSpeed());

        LoggerService.debug("troop {} timeToTomorrow {} today farm time {} timeLimitLeft {}  loadLeft {} resLoad {} loadLimitLeft {} ", troopInfo.getId(),
                timeToTomorrow, todayLeftFarmTime, timeLimitLeft, loadLeft, resLoad, loadLimitLeft);

        return (Math.min(timeLimitLeft, loadLimitLeft)) * Time.Second;
    }

    public void addFarmedHighEnergeOre(TroopInfo troopInfo, HighEnergeOreFarmConf conf, UserHighEnergeOre userHighEnergeOre) {
        //采集可能跨天，所以一个表示昨天的采集时间，一个表示今天采集时间
        int yesterdayTime = 0;
        int todayTime = 0;
        long now = Time.nowLong();
        if (GameUtility.isSameDate(now, troopInfo.getRefreshFarmTime())) {
            todayTime = (int) ((now - troopInfo.getRefreshFarmTime()) / 1000);
        } else {
            todayTime = (int) ((now - GameUtility.getStartTime(now)) / 1000);
            yesterdayTime = (int) ((now - troopInfo.getRefreshFarmTime()) / 1000) - todayTime;
        }

        todayTime = Math.min(todayTime, GlobalConf.instance.getHighEnergeOreFarmTime() - userHighEnergeOre.getFarmTime());
        int farmRes = Math.round(troopInfo.getFarmSpeed() * (todayTime + yesterdayTime));
        if (farmRes > 0) {
            int loadRate = FarmPointConfManager.getInstance().getResourceLoadRate(GlobalType.highEnergeOre.id());
            int load = loadRate * farmRes;
            farmRes = Math.max(0, Math.min(troopInfo.getResourceLoadLeft(), load)) / loadRate;
            troopInfo.setRefreshFarmTime(now);
            int resourceCount = troopInfo.getResource(GlobalType.highEnergeOre.id());
            troopInfo.setResource(GlobalType.highEnergeOre.id(), resourceCount + farmRes);
            TroopService.instance.update(troopInfo);

            userHighEnergeOre.setFarmTime(userHighEnergeOre.getFarmTime() + todayTime);
            this.update(userHighEnergeOre);
            LoggerService.debug("add farmed high energe ore! user={}, troop={}, farmspeed={}, todayTime={}, yesterdayTime={}, farmRes={}",
                    troopInfo.getUserId(), troopInfo.getId(), troopInfo.getFarmSpeed(), todayTime, yesterdayTime, farmRes);
        }
    }


}
