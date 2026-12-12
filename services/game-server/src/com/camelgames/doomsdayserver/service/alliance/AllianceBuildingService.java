package com.camelgames.doomsdayserver.service.alliance;

import com.camelgames.Assertion;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.AllianceHonourBuildingMailType;
import com.camelgames.doomsdayserver.GameEnums.AllianceLogType;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceCarnivalBuilding;
import com.camelgames.doomsdayserver.bean.AllianceFlagRank;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.oplog.OperateAllianceUpgradeLog;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.AllianceBuildingHonourConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingLevelConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishAllianceBossBuildingBurnEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceBuildingBurnEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceBuildingEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceHonourBuildingEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FrequencyManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.AlliancePortalManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.StrongholdNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.TowerManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class AllianceBuildingService {

    public static AllianceBuildingService instance;
    GameStorageManager storageManager;

    public AllianceBuildingService() {
        instance = this;
    }

    public void create(AllianceBuildingInfo worldBuilding) {
        storageManager.create(worldBuilding);
    }

    public void delete(AllianceBuildingInfo worldBuilding) {
        storageManager.delete(worldBuilding);
    }

    public void update(AllianceBuildingInfo worldBuilding) {
        storageManager.update(worldBuilding);
    }

    public List<AllianceBuildingInfo> getAllianceBuildings(long allianceId) {
        return storageManager.query(AllianceBuildingInfo.class, allianceId);
    }

    public void create(AllianceFlagRank flagRank) {
        storageManager.create(flagRank);
    }

    public void update(AllianceFlagRank flagRank) {
        storageManager.update(flagRank);
    }

    public List<AllianceFlagRank> getAllianceFlagRanks(long allianceId) {
        return storageManager.query(AllianceFlagRank.class, allianceId);
    }

    public AllianceBuildingInfo createBuilding(int gid, final long allianceId, long nodeId, long userId) {
        Assertion.isTrue(WorldMapRegionManager.instance.isNodeRegionOpen(nodeId), RPCErrorType.ErrorRegionNotOpen, "region not open, can not create alliance building!userid=%d, gid=%d, nodeId=%d",
                userId, gid, nodeId);
        
        FrequencyManager.checkFreq(nodeId, gid, userId);

        AllianceBuildingInfo building = null;
        GlobalType type = GlobalType.get(gid);
        
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
            building = this.getAllianceBuilding(allianceId, gid);
            if (!building.isDemolished() && building.getNodeId() != -1) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "alliance honour building already create");
            }
        } else if (isUniqueBuilding(gid)) {
            building = this.getAllianceBuilding(allianceId, type);
            if (building != null && !building.isDemolished()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "alliance building exists already");
            }
        } else {
            int existedCount = this.getAllianceBuildings(allianceId, type).size();
            if (existedCount >= this.getBuildCountLimit(allianceId, type)) {
                if (type == GlobalType.mapAllianceFlag) {
                    throw RPCExceptions.error(RPCErrorType.ErrorAllianceFlagCount);
                } else {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
            }
        }

        if (gid == GlobalType.mapAllianceCity.id()) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            Assertion.isTrue(alliance.getScore() >= GlobalConf.instance.getBuildAllianceMajoCityCost(), RPCErrorType.ErrorAllianceScoreNotEnoughToBuildAllianceCity, "");
            Assertion.isTrue(AllianceService.instance.isAllianceChief(userId), RPCErrorType.ErrorDataError, "user %d must be alliance chief", userId);
            AllianceService.instance.changeAlliancePoint(allianceId, -GlobalConf.instance.getBuildAllianceMajoCityCost());
            AllianceService.instance.addAlliancePointLog(userId, GlobalType.alliancePoint.id(), -GlobalConf.instance.getBuildAllianceMajoCityCost(), "build_alli_city");
        }
        if (gid == GlobalType.mapAllianceHieron.id()) {
//            int totalDonateLevel = AllianceTechService.instance.getAllianceTechTotalLevel(allianceId);
            AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
            Assertion.isTrue(allianceCity.getLevel() + 1 >= GlobalConf.instance.getAlliHieronOpenTechLevel(), RPCErrorType.ErrorDataError, "");

        }
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
            int rank = AllianceService.instance.getAllianceMemberRank(building.getAllianceId(), userId);
            Assertion.isTrue(rank >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough", userId);
        }
        if (building == null) {
            if (gid != GlobalType.mapAllianceCity.id()) {
                AllianceBuildingInfo allianceCity = this.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
                if (allianceCity == null || allianceCity.isDemolished()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorAllianceCityNotExisted);
                }
            }
            building = new AllianceBuildingInfo();
            building.setGid(gid);
            building.setAllianceId(allianceId);
            this.create(building);
        } else if (building.isDemolished()) {
            Assertion.isTrue(building.getRebuildCdLeftTime() <= 0, RPCErrorType.ErrorAllianceBuildingCD,
                    "alliance building in cd, can not create!gid=%d, allianceId=%d, node=%d, userId=%d, buildingId=%d", gid, allianceId, nodeId, userId,
                    building.getId());
        }


        AllianceBuildingConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid);
        building.resetHp(conf.getHp());
        building.setNodeId(nodeId);
        building.setDemolished(false);
        building.setRebuildCdFinishTime(0);
        this.update(building);
        AllianceMapNode mapNode = MapNodeManager.getInstance().createAllianceMapNode(building.getNodeId(), building.getAllianceId(), building.getId(), building.getGid(), building.getFinishBurnTime(),
                building.getStartBurnTime(), building.getStartRecoverTime(), building.getHp(), 0, 0L, building.getLevel());
        
        if (WorldMapManager.instance.isRectIntersectBlackLand(mapNode.getRect())) {
            throw RPCExceptions.error(RPCErrorType.ErrorCanNotCreateAllianceBuildingInBlackland);
        }

        boolean isOverlapAnotherAlliance = TerritoryManager.instance.isOverlapAnotherAlliance(allianceId, mapNode.getTerritoryRect());
        boolean isInFriendOrSelfOrNoTerritory = TerritoryManager.instance.isInFriendOrSelfOrNoTerritory(mapNode.getTerritoryRect(), allianceId);
        boolean isSubSetOfSelfTerritory = TerritoryManager.instance.isSubSetOfSelfTerritory(mapNode.getTerritoryRect(), allianceId);

        switch (GlobalType.get(gid)) {
        case mapAllianceCity:
            Assertion.isFalse(isOverlapAnotherAlliance, RPCErrorType.ErrorDataError, "");
            AlliBattleService.instance.updateAllianceCity(allianceId, false);
            AllianceTaskService.instance.doAlliCityTask(allianceId);
            AllianceService.instance.refreshAllianceMoveCityCenterInfo(allianceId);
            AllianceStageTaskService.instance.recordStageTask(allianceId, AllianceTaskType.allianceCityLv, 1);
            logAllianceCityUpgrade(allianceId, userId, 0);
            break;
        case mapAlliancePortalGate:
            Assertion.isTrue(isInFriendOrSelfOrNoTerritory, RPCErrorType.ErrorDataError, "create %s failed, not in self or friend territory", mapNode.getType().toString());
            break;
        case mapAllianceHonourGVGBronze:
        case mapAllianceHonourGVGSilver:
        case mapAllianceHonourGVGGolden:
        case mapAllianceHonourTkBronze:
        case mapAllianceHonourTkSilver:
        case mapAllianceHonourTkGolden:
        case mapAllianceHonourSW1:
        case mapAllianceHonourSW2:
        case mapAllianceHonourSW3:
        case mapAllianceHonourSW4:
        case mapAllianceHonourSW5:
            Assertion.isTrue(isSubSetOfSelfTerritory, RPCErrorType.ErrorDataError, "create %s failed, not in self territory", mapNode.getType().toString());
            break;
        default:
            Assertion.isFalse(isOverlapAnotherAlliance, RPCErrorType.ErrorDataError, "");
            Assertion.isTrue(mapNode.isInTerritory(), RPCErrorType.ErrorDataError, "create %s failed, not in territory, alliance %d, x %d, y %d", mapNode.getType().toString(), allianceId, MapNode
                    .idToX(nodeId), MapNode.idToY(nodeId));
            break;
        }

        switch (GlobalType.get(gid)) {
        case mapAllianceFlag:
            //            int count = this.getAllianceBuildings(allianceId, GlobalType.mapAllianceFlag).size();
            //            updateAllianceBuildingLevel(allianceId, GlobalType.mapAllianceCity, count);
            addAllianceFlagRank(allianceId, userId);

            Mails.sendCreateAllianceFlagMail(building, userId);
            addAllianceFlagLog(building, userId, "create");
            AllianceStageTaskService.instance.recordStageTask(allianceId, AllianceTaskType.createFlag, 1);
            AllianceService.instance.changeBulidAlliFlagNextTime(allianceId);
//            AllianceTaskService.instance.doFlagTask(allianceId);
            break;
        case mapAlliancePortalGate:
            AllianceBuildingInfo portalA = this.getAllianceBuilding(allianceId, GlobalType.mapAlliancePortalTower);
            if (portalA == null || portalA.isDemolished()) {
                throw RPCExceptions.error(RPCErrorType.ErrorAlliancePortalTowerNotExist);
            }
            building.setRebuildCdFinishTime(Time.nowInt() + GlobalConf.instance.getAlliancePortalGateBuildingTime());
            this.update(building);
            mapNode.setRebuildCdFinishTime(building.getRebuildCdFinishTime());
            mapNode.update();
            ScheduleEventManager.instance.submit(new FinishAllianceBuildingEvent(building.getAllianceId(), building.getId(), building.getRebuildCdFinishTime()));
            break;
        case mapAllianceTechBuilding1:
        case mapAllianceTechBuilding2:
        case mapAllianceTechBuilding3:
            AllianceTechService.instance.refreshAllianceEffects(building.getAllianceId());
            break;
        case mapAllianceHieron:
            AllianceSkillService.instance.initAllianceSkill(building.getAllianceId());
            break;
        default:
            break;
        }

        if (gid == GlobalType.mapAlliancePortalGate.id()) {
            WorldAllianceManager.getInstance().getAllianceLogger(building.getAllianceId()).addPortableGateEvent(AllianceLogType.eventStartPortableGateConstruct);
        } else {
            WorldAllianceManager.getInstance().getAllianceLogger(building.getAllianceId()).addBuildingConstructEvent(userId, building.getGid());
        }

        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
            int unBuild = AllianceBuildingService.instance.getUnbuildHonourBuilding(allianceId);
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            for (AllianceMember member : members) {
                if (member.getRank() >= ConstantConfig.alliance_member_rank4) {
                    CommonResponse.getUpdate(member.getUserId()).unbuildAllianceHonourBuilding = unBuild;
                }
            }
        }
        
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                TerritoryManager.instance.refreshInactiveTerritory(allianceId);
                AllianceService.instance.refreshAllianceBuffBuildings(allianceId);
                AllianceService.instance.refreshAllianceMembersEffects(allianceId);
                RankingManager.instance.recordRanking(RankInfoType.AllianceTerritory, allianceId);
                RankingManager.instance.recordRanking(RankInfoType.AllianceSuperResource, allianceId);
                RankingManager.instance.recordRanking(RankInfoType.AllianceBuffBuilding, allianceId);
                AllianceRaidService.instance.refreshAllianceRaid(allianceId);
                WorldAllianceManager.getInstance().refreshAlliance(allianceId);
            }
        });
        return building;
    }

    public void payAllianceFlag(UserInfo user, boolean useMojo) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        int flagCount = AllianceBuildingService.instance.getAllianceBuildings(user.getAllianceId(), GlobalType.mapAllianceFlag).size();
        int mojo = Math.min(GlobalConf.instance.getFlagInitCostMojo() + (flagCount) * GlobalConf.instance.getFlagAddCostMojo(), GlobalConf.instance.getFlagMaxCostMojo());
        if (useMojo) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            Assertion.isTrue(cityLevel >= GlobalConf.instance.getMinDonateMojoLevel(), RPCErrorType.ErrorBuildingAllianceFlagWithMojoLevelError,
                    "user %d building alliance flag with mojo error, city level %d", user.getId(), cityLevel);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
            AllianceService.instance.addAlliancePointLog(user.getId(), GlobalType.freeMojo.id(), -mojo, "build_alli_flag");
        } else {
            if (!AllianceService.instance.isAllianceLeader(user.getId())) {
                throw RPCExceptions.unknow();
            }
            Assertion.isTrue(allianceInfo.getScore() >= mojo * GlobalConf.instance.getFlagMojoToScore(), RPCErrorType.ErrorNoMoreSource, "alliance %d score not enough", user.getAllianceId());
            AllianceService.instance.changeAlliancePoint(allianceInfo.getId(), -mojo * GlobalConf.instance.getFlagMojoToScore());
            AllianceService.instance.addAlliancePointLog(user.getId(), GlobalType.alliancePoint.id(), -mojo * GlobalConf.instance.getFlagMojoToScore(), "build_alli_flag");
        }
    }

    //    private void updateAllianceBuildingLevel(long allianceId, GlobalType type, int count) {
    //        AllianceBuildingInfo buildingInfo = this.getAllianceBuilding(allianceId, type);
    //        int level = 0;
    //        AllianceBuildingConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(type.getId());
    //        while (true) {
    //            if (count < conf.getLevelUpFactor() * (Math.pow(2, level) - 1)) {
    //                break;
    //            }
    //            level++;
    //        }
    //
    //        buildingInfo.setLevel(level - 1);
    //        this.update(buildingInfo);
    //        if (buildingInfo.isDemolished())
    //            return;
    //        AllianceMapNode mapNode = (AllianceMapNode) MapNodeManager.getInstance().getMapNodeWrite(buildingInfo.getNodeId());
    //        mapNode.setLevel(buildingInfo.getLevel());
    //        mapNode.update();
    //    }

    public AllianceBuildingInfo getAllianceBuilding(long allianceId, long buildingId) {
        AllianceBuildingInfo ret = storageManager.get(AllianceBuildingInfo.class, allianceId, buildingId);
        return ret;
    }
    
    public AllianceBuildingInfo getAllianceBuilding(long allianceId, int gid) {
        AllianceBuildingInfo ret = null;
        for (AllianceBuildingInfo building : this.getAllianceBuildings(allianceId)) {
            if (building.getGid() == gid) {
                ret = building;
                break;
            }
        }
        return ret;
    }

    public AllianceBuildingInfo getAllianceBuilding(long allianceId, GlobalType globalType) {
        AllianceBuildingInfo ret = null;
        for (AllianceBuildingInfo building : this.getAllianceBuildings(allianceId)) {
            if (building.getGid() == globalType.getId()) {
                ret = building;
                break;
            }
        }
        return ret;
    }
    
    public int getUnbuildHonourBuilding(long allianceId) {
        int count = 0;
        for (AllianceBuildingInfo building : this.getAllianceBuildings(allianceId)) {
            if (AllianceBuildingConfManager.getInstance().isHonourBuilding(building.getGid())) {
                if (building.isDemolished() || building.getNodeId() == -1) {
                    count++;
                }
            }
        }
        return count;
    }
    
    public List<AllianceBuildingInfo> getValidAllianceHonorBuildingInfo(long allianceId) {
        List<AllianceBuildingInfo> ret = Lists.newArrayList();
        for (AllianceBuildingInfo building : this.getAllianceBuildings(allianceId)) {
            if (AllianceBuildingConfManager.getInstance().isHonourBuilding(building.getGid())) {
                if (building.getNodeId() != -1 && !building.isDemolished() &&  building.getExpiredTime() >= Time.nowInt()) {
                    ret.add(building);
                }
            }
        }
        return ret;
    }
    
    public List<AllianceBuildingInfo> getAllianceBuildings(long allianceId, GlobalType globalType) {
        List<AllianceBuildingInfo> ret = new ArrayList<AllianceBuildingInfo>();
        for (AllianceBuildingInfo building : this.getAllianceBuildings(allianceId)) {
            if (building.getGid() == globalType.getId()) {
                ret.add(building);
            }
        }
        return ret;
    }

    public int getBuildCountLimit(long allianceId, GlobalType type) {
        switch (type) {
        case mapAllianceCity:
        case mapAllianceTechBuilding1:
        case mapAllianceTechBuilding2:
        case mapAllianceTechBuilding3:
        case mapAllianceStronghold:
        case mapAllianceHieron:
        case mapAllianceHonourGVGBronze:
        case mapAllianceHonourGVGSilver:
        case mapAllianceHonourGVGGolden:
        case mapAllianceHonourTkBronze:
        case mapAllianceHonourTkSilver:
        case mapAllianceHonourTkGolden:
        case mapAllianceHonourSW1:
        case mapAllianceHonourSW2:
        case mapAllianceHonourSW3:
        case mapAllianceHonourSW4:
        case mapAllianceHonourSW5:
            return 1;
        case mapAllianceFlag:
            return GlobalConf.instance.getAllianceFlagCount() + AllianceTechService.instance.getTechEffectValue(allianceId, TechEffectType.allianceFlagLimit);
        default:
            throw new UnknownException("unknown type " + type.toString());
        }
    }

    public void refreshAllianceNodeHpInfo(AllianceBuildingInfo building) {
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
        if (node.isAllianceNode()) {
            AllianceMapNode mapNode = (AllianceMapNode) node;
            mapNode.setBurning(building.isBurning());
            mapNode.setFinishBurnTime(building.getFinishBurnTime());
            mapNode.setStartBurnTime(building.getStartBurnTime());
            mapNode.setStartRecoverTime(building.getStartRecoverTime());
            mapNode.setHp(building.getHp());
            mapNode.setAllianceBossGlobalId(building.getGlobalStateId());
            mapNode.needSync();
            mapNode.update();
        }
    }

    public BurningBuild damage(AllianceBuildingInfo building, long totalPower) {
        if (building.getGid() == GlobalType.mapAlliancePortalGate.id()) {
            building.deltaHp(-GlobalConf.instance.getAlliancePortalGateAttackDamage());
        }

        if (building.getGid() == GlobalType.mapAllianceFlag.id() && AllianceBossService.instance.allianceBossCanFight(building.getAllianceId())) {
            building.damageFlagInBoss();
            FinishAllianceBossBuildingBurnEvent bossEvent = new FinishAllianceBossBuildingBurnEvent(building.getAllianceId(), building.getId(), building.getFinishBurnTime(), building
                    .getGlobalStateId());
            ScheduleEventManager.instance.submit(bossEvent);
        } else {
            if (totalPower > 0) {
                building.damageWithPower(totalPower);
            } else {
                building.damage();
            }
            LoggerService.debug("FinishAllianceBuildingBurnEvent damage, allianceId {}, buildingId {} is null ", building.getAllianceId(), building.getId());
            FinishAllianceBuildingBurnEvent event = new FinishAllianceBuildingBurnEvent(building.getAllianceId(), building.getId(), building.getFinishBurnTime());
            ScheduleEventManager.instance.submit(event);
        }

        AllianceBuildingService.instance.refreshAllianceNodeHpInfo(building);
        int burnTime = building.getFinishBurnTime() - building.getStartBurnTime();

        this.update(building);
        return BurningBuild.of(building.getHp(), building.maxHp(), burnTime);
    }

    public void finishBurning(AllianceBuildingInfo building) {
        building.finishBurning();
        building.startRecover();
        update(building);
        AllianceBuildingService.instance.refreshAllianceNodeHpInfo(building);
    }

    public void clearAllianceBossBurning(AllianceBuildingInfo building) {
        building.finishBurning();
        update(building);
        AllianceBuildingService.instance.refreshAllianceNodeHpInfo(building);
        // 移除burningEvent
        ScheduleEventManager.instance.cancelFuture(FinishAllianceBossBuildingBurnEvent.getAllianceBossBurnEventId(building.getId()));
    }

    public void destory(AllianceBuildingInfo building, boolean needSendMail) {
        final long allianceId = building.getAllianceId();
        long allianceNodeId = building.getNodeId();

        AllianceBuildingConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(building.getGid());
        if (building.getGid() != GlobalType.mapAllianceFlag.id()) {
            if (!conf.canDemolish()) {
                throw RPCExceptions.unknow();
            }
        }

        boolean needClearNode = true;
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(building.getGid())) {
            if (building.getNodeId() == -1) {
                needClearNode = false;
            }
        }

        if (needClearNode && !building.isDemolished()) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
            AllianceMapNode buildingNode = (AllianceMapNode) mapNode;

            Assertion.isFalse(buildingNode.isAllianceFlagAndBossOpen(), "allianceId:%s,buildingId:%s is in alliance boss can not demolish", building.getAllianceId(), building.getId());
            if (buildingNode.getAllianceId() == building.getAllianceId()) {
                buildingNode.needSync();
                buildingNode.delete();
            }
        }

        if (needSendMail)
            Mails.sendDestroyAllianceBuildingMail(building);

        if (conf.canDemolish()) {
            building.setDemolished(true);
            building.setRebuildCdFinishTime(Time.nowInt() + conf.getRecoverTime());
            building.clearAttackers();
            update(building);
        } else {
            delete(building);
        }

        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                TerritoryManager.instance.refreshInactiveTerritory(allianceId);
                AllianceService.instance.refreshAllianceBuffBuildings(allianceId);
                AllianceService.instance.refreshAllianceMembersEffects(allianceId);
                RankingManager.instance.recordRanking(RankInfoType.AllianceTerritory, allianceId);
                RankingManager.instance.recordRanking(RankInfoType.AllianceSuperResource, allianceId);
                RankingManager.instance.recordRanking(RankInfoType.AllianceBuffBuilding, allianceId);
            }
        });

        AllianceBuildingService.instance.updateAllianceBuildingBurnNum(allianceId);

        TowerManager.instance.destoryAllianceMapNode(allianceId, allianceNodeId);
        switch (GlobalType.get(building.getGid())) {
        case mapAllianceCity:
            // if (KingdomWarService.instance.isCrownAlliance(building.getAllianceId())) {
            //     if (KingdomWarService.instance.isInCrownGuard() || KingdomWarService.instance.isInCrownMarching()) {
            //         KingdomWarService.instance.startCrownMarchingStage();
            //     }
            // }

            // 联盟主殿被摧毁,结束联盟boss战
            if (AllianceBossService.instance.allianceBossCanFight(allianceId)) {
                AllianceBossService.instance.submitMainCityDestroyEvent(allianceId);
            }

            AllianceBuildingInfo stronghold = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceStronghold);
            if (stronghold != null && !stronghold.isDemolished()) {
                this.destory(stronghold, needSendMail);
            }

            AllianceBuildingInfo portalTower = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAlliancePortalTower);
            if (portalTower != null && !portalTower.isDemolished()) {
                this.destory(portalTower, needSendMail);
            }

            AllianceBuildingInfo hieron = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceHieron.id());
            if (hieron != null && !hieron.isDemolished()) {
                this.destory(hieron, needSendMail);
            }

            AlliBattleService.instance.updateAllianceCity(allianceId, true);
            AllianceService.instance.refreshAllianceMoveCityCenterInfo(allianceId);
            break;
        case mapAlliancePortalTower:
            AllianceBuildingInfo portalGate = this.getAllianceBuilding(allianceId, GlobalType.mapAlliancePortalGate);
            if (portalGate != null && !portalGate.isDemolished()) {
                destory(portalGate, needSendMail);
            }
            break;
        case mapAlliancePortalGate:
            AlliancePortalManager.instance.destoryPortalLine(building.getAllianceId());
            WorldAllianceManager.getInstance().getAllianceLogger(building.getAllianceId()).addPortableGateEvent(AllianceLogType.eventDemolishPortableGate);
            break;
        case mapAllianceTechBuilding1:
        case mapAllianceTechBuilding2:
        case mapAllianceTechBuilding3:
            AllianceTechService.instance.refreshAllianceEffects(building.getAllianceId());
            break;
        default:
            break;
        }
    }

    public void upgrade(long userId, AllianceBuildingInfo building) {
        AllianceBuildingConf buildingConf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(building.getGid());

        Assertion.isTrue(buildingConf != null, RPCErrorType.ErrorDataError, "can not find building conf!userid=%d, gid=%d", userId, building.getGid());
        Assertion.isTrue(building.getLevel() < buildingConf.getMaxLevel(), RPCErrorType.ErrorDataError, "building already max level!userid=%d, gid=%d", userId,
                building.getGid());

        AllianceBuildingLevelConf levelConf = buildingConf.getLevelConf(building.getLevel() + 1);
        Assertion.isTrue(levelConf != null, RPCErrorType.ErrorDataError, "can not find building level conf!userid=%d, gid=%d, level=%d", userId,
                building.getGid(), building.getLevel());
        int rank = AllianceService.instance.getAllianceMemberRank(building.getAllianceId(), userId);
        Assertion.isTrue(rank >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user rank too low!user=%d, rank=%d", userId, rank);

        int totalTechLevel = AllianceTechService.instance.getAllianceTechTotalLevel(building.getAllianceId());
        Assertion.isTrue(totalTechLevel >= levelConf.getMinDonateLevel(), RPCErrorType.ErrorDataError,
                "total tech level too low!alliance=%d, total tech level=%d, required level=%d", building.getAllianceId(), totalTechLevel,
                levelConf.getMinDonateLevel());

        int costScore = levelConf.getAllianceScore();
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(building.getAllianceId());
        Assertion.isTrue(allianceInfo.getScore() >= costScore, RPCErrorType.ErrorNoMoreSource, "alliance %d score not enough", allianceInfo.getId());
        AllianceService.instance.changeAlliancePoint(allianceInfo.getId(), -costScore);
        AllianceService.instance.addAlliancePointLog(userId, GlobalType.alliancePoint.id(), -costScore, "upgrade_alli_" + building.getGid());

        building.setLevel(building.getLevel() + 1);
        this.update(building);
        
        
        AllianceMapNode mapNode = (AllianceMapNode) MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
        mapNode.setLevel(building.getLevel());
        mapNode.update();
        if (AllianceBuildingConfManager.getInstance().isEffectBuilding(building.getGid())) {
            AllianceTechService.instance.refreshAllianceEffects(building.getAllianceId());
        }
        
        if(building.getGid() == GlobalType.mapAllianceCity.id()){
            Mails.sendAllianceLevelUp(building.getAllianceId(), building.getLevel());
            AllianceStageTaskService.instance.recordStageTask(building.getAllianceId(), AllianceTaskType.allianceCityLv, building.getLevel());
            logAllianceCityUpgrade(building.getAllianceId(), userId, building.getLevel());
        }
    }

    public void demolish(long userId, AllianceBuildingInfo building) {
        int rank = AllianceService.instance.getAllianceMemberRank(building.getAllianceId(), userId);
        if (building.getGid() == GlobalType.mapAllianceCity.id()) {
            if (rank != ConstantConfig.alliance_member_rank5) {
                throw RPCExceptions.unknow();
            }
        } else {
            if (rank < ConstantConfig.alliance_member_rank4) {
                throw RPCExceptions.unknow();
            }
        }
        AllianceMapNode buildingNode = (AllianceMapNode) MapNodeManager.getInstance().getMapNodeRead(building.getNodeId());
        if (buildingNode.isInBattle()) {
            throw RPCExceptions.unknow();
        }

        Assertion.isFalse(buildingNode.isAllianceFlagAndBossOpen(), "allianceId:%s,buildingId:%s is in alliance boss can not demolish", building.getAllianceId(), building.getId());

        destory(building, false);

        if (building.getGid() != GlobalType.mapAlliancePortalGate.id()) {
            WorldAllianceManager.getInstance().getAllianceLogger(building.getAllianceId()).addBuildingDemolishEvent(userId, building.getGid());
        }
        
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(building.getGid())) {
            int unBuild = AllianceBuildingService.instance.getUnbuildHonourBuilding(building.getAllianceId());
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(building.getAllianceId());
            for (AllianceMember member : members) {
                if (member.getRank() >= ConstantConfig.alliance_member_rank4) {
                    CommonResponse.getUpdate(member.getUserId()).unbuildAllianceHonourBuilding = unBuild;
                }
            }
        }
        
        addAllianceFlagLog(building, userId, "demolish");
    }

    public boolean isUniqueBuilding(int gid) {
        switch (GlobalType.get(gid)) {
        case mapAllianceCity:
        case mapAllianceTechBuilding1:
        case mapAllianceTechBuilding2:
        case mapAllianceTechBuilding3:
        case mapAllianceStronghold:
        case mapAlliancePortalTower:
        case mapAlliancePortalGate:
        case mapAllianceHieron:
        case mapAllianceHonourGVGBronze:
        case mapAllianceHonourGVGSilver:
        case mapAllianceHonourGVGGolden:
        case mapAllianceHonourTkBronze:
        case mapAllianceHonourTkSilver:
        case mapAllianceHonourTkGolden:
        case mapAllianceHonourSW1:
        case mapAllianceHonourSW2:
        case mapAllianceHonourSW3:
        case mapAllianceHonourSW4:
        case mapAllianceHonourSW5:
            return true;
        default:
            return false;
        }
    }

    public StrongholdNode findStrongholdNode(MapNode mapNode) {
        AllianceInfo allianceInfo = AllianceService.instance.getMapNodeAlliance(mapNode);
        if (allianceInfo != null) {
            List<AllianceBuildingInfo> strongholdBuildings = this.getAllianceBuildings(allianceInfo.getId(), GlobalType.mapAllianceStronghold);
            for (AllianceBuildingInfo building : strongholdBuildings) {
                if (!building.isDemolished()) {
                    StrongholdNode strongholdNode = (StrongholdNode) MapNodeManager.getInstance().getMapNodeRead(building.getNodeId());
                    if (strongholdNode.isProtect(mapNode)) {
                        return strongholdNode;
                    }
                }
            }
        }
        return null;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void addAllianceFlagRank(long allianceId, long userId) {
        List<AllianceFlagRank> ranks = this.getAllianceFlagRanks(allianceId);
        AllianceFlagRank userRank = null;
        for (AllianceFlagRank rank : ranks) {
            if (rank.getUserId() == userId) {
                userRank = rank;
                break;
            }
        }
        if (userRank == null) {
            userRank = new AllianceFlagRank();
            userRank.setUserId(userId);
            userRank.setAllianceId(allianceId);
            userRank.setCount(1);
            this.create(userRank);
        } else {
            userRank.setCount(userRank.getCount() + 1);
            this.update(userRank);
        }
    }


    public void outfireThenRecoverToMax(long userId, long buildingId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        outfireThenRecoverToMaxByBuildingId(user.getAllianceId(), buildingId);
        AllianceBuildingService.instance.updateAllianceBuildingBurnNum(user.getAllianceId());
    }

    public void outfireThenRecoverToMaxByBuildingId(long allianceId, long buildingId) {
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceId, buildingId);

        finishBurning(building);
        int maxHp = building.maxHp();
        int curHp = building.getHp();
        building.deltaHp(maxHp - curHp);

        AllianceBuildingService.instance.update(building);
        AllianceBuildingService.instance.refreshAllianceNodeHpInfo(building);
    }

    public void outfire(UserInfo user, Boolean useMojo, Boolean useAlliancePoint, long buildingId) {
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), buildingId);
        Assertion.notNull(building, RPCErrorType.ErrorDataError, "alliance building %d not exist", buildingId);
        Assertion.isTrue(user.getAllianceId() == building.getAllianceId(), RPCErrorType.ErrorDataError, "alliance %d, user %d not allowed to fireout alliance %d  building %d", user.getAllianceId(),
                user.getId(), building.getAllianceId(), building.getId());
        Assertion.isTrue(building.getGid() != GlobalType.mapAlliancePortalGate.id(), RPCErrorType.ErrorDataError, "can not outfire portal gate");
        // 联盟boss战期间不能恢复联盟旗帜血量
        if (building.getGid() == GlobalType.mapAllianceFlag.id()) {
            Assertion.isFalse(AllianceBossService.instance.allianceBossCanView(user.getAllianceId()), RPCErrorType.ErrorAllianceBoss, "allianceId:" + user.getAllianceId());
        }
        
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
        if (!(node instanceof AllianceMapNode)) {
            return;
        }
        AllianceMapNode allianceMapNode = (AllianceMapNode) node;
        if (!allianceMapNode.isBurning()) { //这种情况一般是并发请求导致的，需要做一下刷新
            allianceMapNode.needSync();
            allianceMapNode.update();
            return;
        }
        int mojo = GlobalConf.instance.getAlliancewallOutfireMojo();
        if (useAlliancePoint != null && useAlliancePoint) { // 使用联盟积分灭火
            Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError, "only alliance leader can use alliance point to outfire building");
            int alliancePoint = mojo * GlobalConf.instance.getAllianceScoreOutfireRatio();
            RewardService.getInstance().pay(user, GlobalType.alliancePoint.id(), alliancePoint);
        } else {
            int score = mojo * GlobalConf.instance.getResChangeRateMap().get(GlobalType.mojo.id()) / 1000;

            Assertion.isTrue(AllianceService.instance.isCanOutfireByMainCiryLevel(user), RPCErrorType.ErrorCityLevelLimit,
                    "Need main city level arrive some level");
            Assertion.isTrue(AllianceService.instance.isCanOutfireByJoinTime(user), RPCErrorType.ErrorOutfireAllianceBuilding2,
                    "Need join time arrive some value");

            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
//            RewardService.getInstance().giveReward(user, GlobalType.allianceScore.id(), score);
            AllianceService.instance.changeAlliancePoint(user.getAllianceId(), score);
            AllianceService.instance.addAlliancePointLog(user.getId(), GlobalType.alliancePoint.id(), score, "outfire");

        }
        finishBurning(building);
        AllianceBuildingService.instance.updateAllianceBuildingBurnNum(user.getAllianceId());
    }

    public void restoreHp(UserInfo user, Boolean useMojo, Boolean useAlliancePoint, long buildingId) {
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d not join an alliance", user.getId());

        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), buildingId);
        Assertion.notNull(building, RPCErrorType.ErrorDataError, "alliance building %d not exist", buildingId);
        Assertion.isTrue(user.getAllianceId() == building.getAllianceId(), RPCErrorType.ErrorDataError,
                "alliance %d, user %d not allowed to fireout alliance %d  building %d", user.getAllianceId(), user.getId(), building.getAllianceId(),
                building.getId());
        Assertion.isTrue(building.getGid() != GlobalType.mapAlliancePortalGate.id(), RPCErrorType.ErrorDataError, "can not outfire portal gate");
//        Assertion.isFalse(building.isBurning(), RPCErrorType.ErrorAllianceBuildingIsBurning, "building %d is burning!", buildingId);
        // 联盟boss战期间不能恢复联盟旗帜血量
        if (building.getGid() == GlobalType.mapAllianceFlag.id()) {
            Assertion.isFalse(AllianceBossService.instance.allianceBossCanView(user.getAllianceId()), RPCErrorType.ErrorAllianceBoss,
                    "allianceId:" + user.getAllianceId());
        }

        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
        if (!(node instanceof AllianceMapNode)) {
            return;
        }
        AllianceMapNode allianceMapNode = (AllianceMapNode) node;
        if (allianceMapNode.getCurrentHp() == allianceMapNode.maxHp()) { //并发问题，强制做一下刷新
            allianceMapNode.needSync();
            allianceMapNode.update();
            return;
        }

        int deltaHp = Math.max(0, building.maxHp() - building.getHp());
        int mojo = (int)(GlobalConf.instance.getAlliancewallDamageRecoverMojo() * deltaHp);
        if (useAlliancePoint != null && useAlliancePoint) {
            Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorDataError,
                    "only alliance leader can use alliance point to restore hp building");
            int alliancePoint = mojo * GlobalConf.instance.getAllianceScoreOutfireRatio();
            RewardService.getInstance().pay(user, GlobalType.alliancePoint.id(), alliancePoint);
        } else {
//            int score = mojo * GlobalConf.instance.getResChangeRateMap().get(GlobalType.mojo.id()) / 1000;
            Assertion.isTrue(AllianceService.instance.isCanOutfireByMainCiryLevel(user), RPCErrorType.ErrorCityLevelLimit,
                    "Need main city level arrive some level");
            Assertion.isTrue(AllianceService.instance.isCanOutfireByJoinTime(user), RPCErrorType.ErrorOutfireAllianceBuilding2,
                    "Need join time arrive some value");
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
//            AllianceService.instance.changeAlliancePoint(user.getAllianceId(), score);
//            AllianceService.instance.addAlliancePointLog(user.getId(), GlobalType.alliancePoint.id(), score, "restoreHp");
        }
        building.deltaHp(deltaHp);
        AllianceBuildingService.instance.update(building);
        AllianceBuildingService.instance.refreshAllianceNodeHpInfo(building);
    }

    public void updateAllianceBuildingBurnNum(long allianceId) {
        int burnNum = this.getAllianceBuildingBurnNumByAllianceId(allianceId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            CommonResponse.getUpdate(mem.getUserId()).allianceBuildingBurnNum = burnNum;
        }
    }

    public int getAllianceBuildingBurnNumByUserId(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser.hasAlliance()) {
            return getAllianceBuildingBurnNumByAllianceId(worldUser.getAllianceId());
        }
        return 0;
    }

    public int getAllianceBuildingBurnNumByAllianceId(long allianceId) {
        int num = 0;
        List<AllianceBuildingInfo> buildings = this.getAllianceBuildings(allianceId);
        for (AllianceBuildingInfo build : buildings) {
            if (build.isBurnTo0())
                num++;
        }
        return num;
    }

    public void finishBuilding(AllianceBuildingInfo building) {
        switch (GlobalType.get(building.getGid())) {
        case mapAlliancePortalGate:
            building.setRebuildCdFinishTime(0);
            update(building);
            AllianceBuildingInfo portalA = this.getAllianceBuilding(building.getAllianceId(), GlobalType.mapAlliancePortalTower);
            AlliancePortalManager.instance.createPortalLine(building.getAllianceId(), portalA.getNodeId(), building.getNodeId());
            countDownAlliancePortalGateHp(building);
            AlliancePortalManager.instance.transportToGate(building.getAllianceId());

            WorldAllianceManager.getInstance().getAllianceLogger(building.getAllianceId()).addPortableGateEvent(AllianceLogType.eventFinishPortableGateConstruct);

            Mails.sendAllianceBuildingConstruct(building);
            break;
        default:
            break;
        }

    }

    private void countDownAlliancePortalGateHp(AllianceBuildingInfo building) {
        building.damage(building.maxHp(), GlobalConf.instance.getAlliancePortalGateHpDownSpeed());
        AllianceBuildingService.instance.refreshAllianceNodeHpInfo(building);
        LoggerService.debug("FinishAllianceBuildingBurnEvent countDownAlliancePortalGateHp, allianceId {}, buildingId {} is null ", building.getAllianceId(), building.getId());
        FinishAllianceBuildingBurnEvent event = new FinishAllianceBuildingBurnEvent(building.getAllianceId(), building.getId(), building.getFinishBurnTime());
        ScheduleEventManager.instance.submit(event);
        this.update(building);
    }

    public void payAlliancePortalGate(UserInfo user, Boolean useMojo) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        int mojo = GlobalConf.instance.getPortalGateCostMojo();
        if (useMojo) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
            AllianceService.instance.addAlliancePointLog(user.getId(), GlobalType.freeMojo.id(), -mojo * GlobalConf.instance.getFlagMojoToScore(), "build_alli_portal_gate");
        } else {
            if (!AllianceService.instance.isAllianceLeader(user.getId())) {
                throw RPCExceptions.unknow();
            }
            Assertion.isTrue(allianceInfo.getScore() >= mojo * GlobalConf.instance.getFlagMojoToScore(), "alliance %d score not enough", user.getAllianceId());
            AllianceService.instance.changeAlliancePoint(allianceInfo.getId(), -mojo * GlobalConf.instance.getFlagMojoToScore());
            AllianceService.instance.addAlliancePointLog(user.getId(), GlobalType.alliancePoint.id(), -mojo * GlobalConf.instance.getFlagMojoToScore(), "build_alli_portal_gate");
        }
    }

    public int getAlliancePortalGateStatus(long allianceId) {
        AllianceBuildingInfo build = this.getAllianceBuilding(allianceId, GlobalType.mapAlliancePortalGate);
        if (build != null && !build.isDemolished()) {
            return Time.nowInt() >= build.getRebuildCdFinishTime() ? 2 : 1;
        }
        return 0;
    }

    public boolean isOpenHieron(long allianceId) {
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceHieron);
        return building != null;
    }

    public Map<Integer, Integer> getEffect(long allianceId) {
        if (allianceId == 0) {
            return new HashMap<Integer, Integer>();
        }
        List<AllianceBuildingInfo> buildings = getAllianceBuildings(allianceId);
        Map<Integer, Integer> resultMap = new HashMap<Integer, Integer>();
        for (AllianceBuildingInfo b : buildings) {
            if (!b.isTakeEffect()) {
                continue;
            }
            Map<Integer, Integer> map = AllianceBuildingConfManager.getInstance().getBuildingEffect(b.getGid(), b.getLevel());
            if (map != null) {
                if (resultMap.size() == 0) {
                    resultMap.putAll(map);
                } else {
                    for (Entry<Integer, Integer> entry : map.entrySet()) {
                        int gid = entry.getKey();
                        int value = entry.getValue();
                        Integer oldvalue = resultMap.get(gid);
                        if (oldvalue != null) {
                            value += oldvalue.intValue();
                        }
                        resultMap.put(gid, value);
                    }
                }
            }
        }
        return resultMap;
    }

    public void addAllianceFlagLog(AllianceBuildingInfo build, long userId, String desc) {
        if (build.getGid() != GlobalType.mapAllianceFlag.id())
            return;
        try {
            int terrSize = 0;
            long[] territories = TerritoryManager.instance.getAllianceTerritories(build.getAllianceId(), false);
            if (territories != null) {
                terrSize = territories.length;
            }
            RewardLog log = new RewardLog(terrSize, MapNode.idToX(build.getNodeId()), MapNode.idToY(build.getNodeId()), String.valueOf(userId),
                    String.valueOf(build.getNodeId()), desc);
            log.setLogName("alli_flag_op");
            RequestContext.addRewardLog(build.getAllianceId(), log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }
    
    public void logAllianceCityUpgrade(long allianceId,long userId,int level){
    	OperateAllianceUpgradeLog log = new OperateAllianceUpgradeLog();
        log.setUserId(userId);
        log.setAllianceId(allianceId);;
        log.setLevel(level);;
        log.setOperateTime(Time.nowLong());
        
        this.storageManager.create(log);
    }
    
    public void createAllianceHonourBuilding(long allianceId, int gid) {
        if (!AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceHonourBuildingErrorGid);
        }
        AllianceBuildingInfo building = this.getAllianceBuilding(allianceId, gid);
        if (building != null) {
            LoggerService.error("createAllianceHonourBuilding alliance {} has building {}", allianceId, gid);
            return;
        }
        building = new AllianceBuildingInfo();
        building.setGid(gid);
        building.setAllianceId(allianceId);   
        AllianceBuildingConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid);
        AllianceBuildingHonourConf honourConf = conf.getHonourConf();
        building.resetHp(conf.getHp());
        building.setNodeId(-1);
        building.setDemolished(false);
        building.setRebuildCdFinishTime(0);
        building.setExpiredTime(honourConf.getDuration() + Time.nowInt());
        this.create(building);
        ScheduleEventManager.instance.submit(new FinishAllianceHonourBuildingEvent(allianceId, building.getId(), building.getExpiredTime()));
        
        int unBuild = AllianceBuildingService.instance.getUnbuildHonourBuilding(allianceId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            if (member.getRank() >= ConstantConfig.alliance_member_rank4) {
                CommonResponse.getUpdate(member.getUserId()).unbuildAllianceHonourBuilding = unBuild;
            }
        }
        Mails.sendAllianceHonourBuildingMail(allianceId, AllianceHonourBuildingMailType.Reward.id(), gid, honourConf.getDuration());
    }
    
    public AllianceCarnivalBuilding getAllianceCarnivalBuilding(long allianceId) {
    	AllianceCarnivalBuilding carnivalBuilding = storageManager.getCross(AllianceCarnivalBuilding.class, allianceId);
        return carnivalBuilding;
    }

    public void createAllianceCarnivalBuilding(AllianceCarnivalBuilding building) {
        storageManager.create(building);
    }


    public void updateAllianceCarnivalBuilding(AllianceCarnivalBuilding building) {
        storageManager.update(building);
    }
}
