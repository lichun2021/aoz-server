package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.AutomaticKillMonsterEnum;
import com.camelgames.doomsdayserver.GameEnums.BuildingOperationType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TranslatorTextType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceCarnivalBuilding;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonsterLog;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic.UserBattleStatType;
import com.camelgames.doomsdayserver.bean.UserHighEnergeOre;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserPveChapter;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PveConf;
import com.camelgames.doomsdayserver.configs.PveConf.PveLevelConf;
import com.camelgames.doomsdayserver.configs.RemKillBaseConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAutomaticKillMonster;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAutomaticKillMonsterLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAutomaticKillMonsterStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFindAllianceMovePos;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFindNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFindPve;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFinishMiniMapGuide;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFinishPveTip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceMiniMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBuffBuildingInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetFarmInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchDistance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMiniMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetServerMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSimpleFarmInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCJumpServerPrepare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCMoveCity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryHighEnergeOreDetails;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryRemKillDetails;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRecallMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardPve;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSpeedUpMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapCarnivalBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWorldBuildingOperation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAutomaticKMLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuffBuildingInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFarmInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFarmInfo.ViewFarmInfoItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapBuildingPos;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRemKillDetail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.AutomaticKMService;
import com.camelgames.doomsdayserver.service.BotDetectService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.DecorateService;
import com.camelgames.doomsdayserver.service.EquipService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.FrequencyManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserBadgeBuffService;
import com.camelgames.doomsdayserver.service.UserPveChapterService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserSwitchService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WeekCardService;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.antibot.BotDetectV2Service;
import com.camelgames.doomsdayserver.service.antibot.BotDetectV3Service;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobAlli;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.AllianceCarnivalCityNode;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.BuffBuildingNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.TreasureNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMapRegion;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@RPCAnnotation
public class WorldMapHandler {
    private static ConcurrentHashMap<Long, Long> lastSyncMiniMapTimeMap = new ConcurrentHashMap<Long, Long>();

    public static WorldMapHandler instance;

    public WorldMapHandler() {
        instance = this;
    }

    private RPCSyncMapData.Response syncMapDataEmptyResult(RPCSyncMapData.Request request) {
        RPCSyncMapData.Response msg = new RPCSyncMapData.Response();
        int x = Math.max(Math.min(WorldMapManager.instance.getMapWidth() - 1, request.x), 0);
        int y = Math.max(Math.min(WorldMapManager.instance.getMapHeight() - 1, request.y), 0);

        long viewportNodeId = MapNode.toId(x, y);
        ViewMapData mapData = ViewService.instance.createViewportMapDataEmpty(viewportNodeId);
        msg.mapData = mapData;
        return msg;
    }

    private void addSyncMapDataLog(long userId, int targetServerId, int x, int y) {
        int cityLevel = CityService.instance.getCityLevel(userId);
        String ip = WorldUserManager.getInstance().getLoginIp(userId);
        if (ip == null) {
            ip = "";
        }
        LoggerService.debug("addSyncMapDataLog (user,cityLevel,ip,fromServerId,targetServerId,x,y)={},{},{},{},{},{},{}",
                userId, cityLevel, ip, ConstantConfig.server_id, targetServerId, x, y);
    }


    @RPCMethodAnnotation
    public RPCSyncMapThumbnail.Response syncMapThumbnail(RequestContext context, RPCSyncMapThumbnail.Request request) {
        UserInfo user = context.getUser();
        if (request.serverId != null && request.serverId != ConstantConfig.server_id) {
            request.fromServerId = null;
            request.reqUserId = user.getId();
            Assertion.isTrue(request.serverId <= 10000, RPCErrorType.ErrorAllianceBattleServerMaintain, "sync legend, allivs, survial, expedition map error");
            RPCSyncMapThumbnail.Response msg = GSService.instance.tryForwardRequest(request.serverId, request, RPCSyncMapThumbnail.Response.class);
            return msg;
        } else {
            Long userId = user != null ? user.getId() : request.reqUserId;
            if (userId != null) {
                user = AccountService.instance.getUserInfo(userId);
            }
            Assertion.notNull(userId, RPCErrorType.ErrorDataError, "request user null");
            RPCSyncMapThumbnail.Response msg = new RPCSyncMapThumbnail.Response();
            if (!ValveManager.instance.isThumbnailShowAllCity()) {
                return msg;
            }
            if (request.viewIndexes != null) {
                ViewMapData mapData = ViewService.instance.createViewportMapThumbnail(user, request.viewIndexes);
                msg.mapData = mapData;
            } else {
                int x = Math.max(Math.min(WorldMapManager.instance.getMapWidth() - 1, request.x != null ? request.x : 0), 0);
                int y = Math.max(Math.min(WorldMapManager.instance.getMapHeight() - 1, request.y != null ? request.y : 0), 0);
                long viewportNodeId = MapNode.toId(x, y);
                ViewMapData mapData = ViewService.instance.createViewportMapThumbnail(user, viewportNodeId);
                msg.mapData = mapData;
            }
            return msg;
        }
    }

    @RPCMethodAnnotation
    public RPCSyncMapData.Response syncMapData(RequestContext context, RPCSyncMapData.Request request) {
        if (request.serverId != null && request.serverId != ConstantConfig.server_id) {
            request.fromServerId = null;
            Assertion.isTrue(request.serverId <= 10000, RPCErrorType.ErrorAllianceBattleServerMaintain, "sync legend, allivs, survial, expedition map error");
            UserInfo user = context.getUser();
            if (user != null) {
                addSyncMapDataLog(user.getId(), request.serverId, request.x,request.y);
                boolean scanConfirm = BotDetectService.instance.addSyncMapRecord(user.getId(), request.serverId, request.x, request.y);
                if (!scanConfirm) {
                    scanConfirm = BotDetectV2Service.instance.addSyncMapRecord(user.getId(), request.serverId, request.x, request.y);
                }
                if (!scanConfirm) {
                    AtomicBoolean emptyResult = new AtomicBoolean();
                    AtomicBoolean scanConfirmResult = new AtomicBoolean();
                    BotDetectV3Service.instance.addSyncMapRecord(user.getId(), request.serverId, request.x, request.y, scanConfirmResult, emptyResult);
                    if (emptyResult.get()) {
                        return syncMapDataEmptyResult(request);
                    }
                }
            }

            RPCSyncMapData.Response msg = GSService.instance.tryForwardRequest(request.serverId, request, RPCSyncMapData.Response.class);
            return msg;
        } else {
            RPCSyncMapData.Response msg = new RPCSyncMapData.Response();
            int x = Math.max(Math.min(WorldMapManager.instance.getMapWidth() - 1, request.x), 0);
            int y = Math.max(Math.min(WorldMapManager.instance.getMapHeight() - 1, request.y), 0);

            long viewportNodeId = MapNode.toId(x, y);
            UserInfo user = context.getUser();
            if (user != null) {
                addSyncMapDataLog(user.getId(), ConstantConfig.server_id, request.x,request.y);
                boolean scanConfirm = BotDetectService.instance.addSyncMapRecord(user.getId(), ConstantConfig.server_id, request.x, request.y);
                if (!scanConfirm) {
                    scanConfirm = BotDetectV2Service.instance.addSyncMapRecord(user.getId(), ConstantConfig.server_id, request.x, request.y);
                }
                if (!scanConfirm) {
                    AtomicBoolean emptyResult = new AtomicBoolean();
                    AtomicBoolean scanConfirmResult = new AtomicBoolean();
                    BotDetectV3Service.instance.addSyncMapRecord(user.getId(), ConstantConfig.server_id, request.x, request.y, scanConfirmResult, emptyResult);
                    if (emptyResult.get()) {
                        return syncMapDataEmptyResult(request);
                    }
                }
            }
            ViewMapData mapData = ViewService.instance.createViewportMapData(user != null ? user.getId() : 0, viewportNodeId);
            msg.mapData = mapData;
            // if (request.serverId == null) {
            if (user != null) {
                WorldMapManager.instance.changeUserViewport(user.getId(), viewportNodeId);
                if (request.needCastle != null && request.needCastle) {
                    MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
                    ViewMapNode view = ViewService.instance.createMapNodeView(user.getId(), cityNode);
                    if (view != null)
                        msg.mapData.getNodes().add(view);
                }
            }
            // }
            return msg;
        }

    }
    
    @RPCMethodAnnotation
    public RPCJumpServerPrepare.Response jumpServerPrepare(RequestContext context, RPCJumpServerPrepare.Request request){
        if (request.serverId != null && request.serverId != ConstantConfig.server_id) {
            request.fromServerId = null;
            RPCJumpServerPrepare.Response msg = GSService.instance.tryForwardRequest(request.serverId, request, RPCJumpServerPrepare.Response.class);
            return msg;
        }else {
            RPCJumpServerPrepare.Response msg = new RPCJumpServerPrepare.Response();
            WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
            Ranking ranking = RankingManager.instance.get(RankInfoType.AlliancePower);
            List<RankUnit> units = ranking.topN(1);
            if(units.size() > 0){
                RankUnit unit = units.get(0);
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(unit.getId());
                if (alliance == null) {
                    LoggerService.error("jumpServerPrepare alliance null id : {}", unit.getId());
                } else {
                    AllianceBuildingInfo allianceBuildingInfo = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), GlobalType.mapAllianceCity);
                    if(allianceBuildingInfo != null){
                        int x = MapNode.idToX(allianceBuildingInfo.getNodeId());
                        int y = MapNode.idToY(allianceBuildingInfo.getNodeId());
                        msg.alliancePosX = x;
                        msg.alliancePosY = y;
                    } 
                }
            }
            msg.worldStage = worldStage.getStageLevel();
            return msg;
        }
    }

    @RPCMethodAnnotation
    public void unSyncMapData(RequestContext context, RPCUnSyncMapData.Request request) {
        UserInfo user = context.getUser();
        WorldMapManager.instance.clearUserViewPort(user.getId());
    }

    @RPCMethodAnnotation
    public void startMarch(RequestContext context, RPCStartMarch.Request request) {
        MarchType marchType = IdEnum.get(MarchType.class, request.cate);
        UserInfo user = context.getUser();
        long destination = MapNode.toId(request.toX, request.toY);
        Assertion.isTrue(WorldMapRegionManager.instance.isNodeRegionOpen(destination), RPCErrorType.ErrorRegionNotOpen, "region not open!user=%d, x=%d, y=%d",
                user.getId(), request.toX, request.toY);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(destination);
        if (marchType == MarchType.npc && targetNode.getId() != destination) {
            LoggerService.debug("startMarch destination wrong! type=npc destination=({},{}), targetNode=({},{})", request.toX, request.toY, targetNode.x(),
                    targetNode.y());
            destination = targetNode.getId();
        }
        if (targetNode.getGid() == GlobalType.mapUraniumMonster.id()) {
            Assertion.isTrue(marchType == MarchType.UraniumMonster, RPCErrorType.ErrorDataError, "user %d invalid rpc request to attack uranium monster!", user.getId());
        } else if (targetNode.getGid() == GlobalType.mapWorldBoss.id()) {
            Assertion.isTrue(marchType == MarchType.attackWorldBoss, RPCErrorType.ErrorDataError, "user %d invalid rpc request to attack world boss monster!", user.getId());
        } else if (targetNode.getGid() == GlobalType.mapWorldBossNew.id()) {
            Assertion.isTrue(marchType == MarchType.attackWorldBossNew, RPCErrorType.ErrorDataError, "user %d invalid rpc request to attack new world boss monster!", user.getId());
        } else if (targetNode.getGid() == GlobalType.mapNpc1.id()) {
            Assertion.isTrue(marchType == MarchType.npc, RPCErrorType.ErrorDataError, "user %d invalid rpc request to attack npc monster!", user.getId());
        } else if (targetNode.getGid() == GlobalType.mapNpc4.id()) {
            Assertion.isTrue(marchType == MarchType.remKill || marchType == MarchType.rally || marchType == MarchType.challengeNpc4, RPCErrorType.ErrorDataError,
                    "user %d invalid rpc request to attack npc4 monster!", user.getId());
        } else if (targetNode.isArtifactBoss()) {
            Assertion.isTrue(marchType == MarchType.rally, RPCErrorType.ErrorDataError,"user %d invalid rpc request to attack artifact monster!", user.getId());
        } else if (targetNode.isSummonMonster()) {
            Assertion.isTrue(marchType == MarchType.rally, RPCErrorType.ErrorDataError,"user %d invalid rpc request to attack summon monster!", user.getId());
        } else if (targetNode.isActivityNpc()) {
            Assertion.isTrue(marchType == MarchType.attackActMonster, RPCErrorType.ErrorDataError,"user %d invalid rpc request to attack activity monster!", user.getId());
        }

        OperateLogService.instance.logFarmVertifyInfo(user, marchType, request.toX, request.toY, request.to_dest);
        if (marchType == MarchType.joinRally || marchType == MarchType.transport) { // 这里为了解决多人同时参加一个集结导致troop_info.rally_partners字段被不同线程覆盖的问题，所以把集结点锁住
            MapNodeManager.getInstance().lockNodes(user.getCityNodeId(), destination);
        } else {
            if ((marchType == MarchType.attack || marchType == MarchType.reinforce)
                    && (targetNode.isCity() || targetNode.isAllianceCity() || targetNode.isKingdomNode() || targetNode.isKingdomTower()
                            || targetNode.isViceCityNode() || targetNode.isActivityNpc())) {
                MapNodeManager.getInstance().lockNodes(user.getCityNodeId(), destination);
            } else {
                MapNodeManager.getInstance().lockUser(user.getId());
            }
        }
        List<Integer> list = request.soldiers;
        Long fighterId = request.fighterId;
        boolean portalAttack = marchType == MarchType.attack && request.portalAttack != null && request.portalAttack;

        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorAllianceBattleJoining, "user %d is join alliance battle", user.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorAllianceBattleJoining, "user %d is join alliance raid", user.getId());
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        
//        Map<Integer, Integer> soldiersMap = GameUtility.convertIntListToMap(request.soldiers);
//        boolean containsZombie = false;
//        if(soldiersMap != null){
//            for(Integer gid : soldiersMap.keySet()){
//               if(GlobalType.isZombieSolider(gid)){
//                   containsZombie = true;
//               }
//            } 
//        }
//        if(containsZombie){
//            Assertion.isTrue(targetNode.canTakeZombie(), RPCErrorType.ErrorDataError, "user %d cant take zombie target is %d", user.getId(),targetNode.getGid());
//        }

        if (targetNode.isCity()) {
            Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(targetNode.getUserId()), RPCErrorType.ErrorCanNotGoToOtherWorld, "user %d is join alliance battle", targetNode.getUserId());
            Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(targetNode.getUserId()), RPCErrorType.ErrorDataError, "user %d is join alliance raid", targetNode.getUserId());
            Assertion.isFalse(LegendWarService.instance.isUserJoinWar(targetNode.getUserId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        }

        if (targetNode.isArtifactBoss()) {
            ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
            Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d artifact boss act is null", user.getId());
            Assertion.isTrue(marchType == MarchType.rally || marchType == MarchType.joinRally, RPCErrorType.ErrorDataError, "user %d artifact march error",
                    user.getId());
        }

        //本服玩家战斗,本服为cn服,全局设置中本服开启了检查,是攻击的联盟建筑  --> 执行检查是否可攻击,
        //2022.08.09 添加泰奇渠道也生效ConstantConfig.taiqiCN
        //2022.10.18 对加入集结打联盟建筑的部队也做check
        boolean joinRallyNeedChk = isJoinRallyNeedChk(request, marchType, user, destination, targetNode);
        chkAttRalJoinRalAllianceBuilding(marchType, user, targetNode, list, fighterId, joinRallyNeedChk);

        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null && war.inMoveCityStage() && !war.isDefSvrInWar()) {
            Assertion.isFalse(CrossKingdomWarService.instance.isJoinCrossWarInAtkSvr(user.getId()), RPCErrorType.ErrorCrossKingdomWarAtkProtect, "");
            if (targetNode.isCity()) {
                Assertion.isFalse(CrossKingdomWarService.instance.isJoinCrossWarInAtkSvr(targetNode.getUserId()), RPCErrorType.ErrorCrossKingdomWarAtkProtect, "");
            }
        }

        SpaceWar spaceWar = SpaceWarService.instance.getCurrentWar();
        SuperCarnivalWar carnivalWar = SuperCarnivalService.instance.getCurrentWar();
        boolean doCastleMarchCheck = false;
        if (spaceWar != null && spaceWar.getStatus() == SpaceWarStatus.Fight) {
            doCastleMarchCheck = true;
        }
        if (carnivalWar != null && carnivalWar.isFight()) {
            doCastleMarchCheck = true;
            if (carnivalWar.isSeizeHall()) {
                if (targetNode.isSuperCarnivalCity()) {
                    long now = Time.nowLong();
                    long attackAlliance = user.getAllianceId();
                    long cityAlliance = MapNodeManager.getInstance().getNodeAllianceId(targetNode);
                    SuperCarnivalWarRobAlli robAlli = SuperCarnivalDbToolManager.instance.findWarRobAlli(carnivalWar.getId(), user.getAllianceId());
                    SuperCarnivalWarRobAlli targetAlli = SuperCarnivalDbToolManager.instance.findWarRobAlli(carnivalWar.getId(), cityAlliance);
                    Assertion.isTrue(robAlli.canInBattle(now), RPCErrorType.ErrorSuperCarnivalTruce, "user alliance %d is in truce.", attackAlliance);
                    Assertion.isTrue(targetAlli.canInBattle(now), RPCErrorType.ErrorSuperCarnivalTruce, "user alliance %d is in truce.", cityAlliance);
                    List<Long> alli = SuperCarnivalDbToolManager.instance.findWarAllis(carnivalWar.getId());
                    Assertion.isTrue(alli != null && alli.contains(attackAlliance), RPCErrorType.ErrorDataError, "user %d alliance not in carnival!", user.getId());
                    if (attackAlliance == cityAlliance) {
                        Assertion.isTrue(!targetNode.getDefendTroops().values().contains(user.getId()), RPCErrorType.ErrorDataError, "user %d already defense node!", user.getId());
                    } else {
                        if (user.isLocalUser()) {
                            if (targetNode.getUserId() != UserInfo.NO_USER) {
                                UserInfo targetUser = AccountService.instance.getUserInfo(targetNode.getUserId());
                                Assertion.isTrue(targetUser.getFromServerId() != ConstantConfig.server_id, RPCErrorType.ErrorDataError, "user %d can not attack friend city!", user.getId());
                            }
                        } else {
                            UserInfo targetUser = AccountService.instance.getUserInfo(targetNode.getUserId());
                            if (targetUser != null) {
                                if (attackAlliance == targetUser.getAllianceId()) {
                                    Assertion.isTrue(!targetNode.getDefendTroops().values().contains(user.getId()), RPCErrorType.ErrorDataError, "user %d already defense node!", user.getId());
                                } else {
                                    Assertion.isTrue(targetUser.getFromServerId() != user.getFromServerId(), RPCErrorType.ErrorDataError, "user %d can not attack friend city!", user.getId());
                                }
                            }
                        }
                    }
                }
            }
        }
        if (doCastleMarchCheck) {
            if (user.getFromServerId() == ConstantConfig.server_id) {
                Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorDataError, "user %d is join stwar, not allowed to attack other in origion server",
                        user.getId());
            } else {
                Assertion.isFalse(targetNode.isKingdomNode() || targetNode.isKingdomTower(), RPCErrorType.ErrorSTWarTroopLimit1,
                        "user %d is join stwar, not allowed to attack kingdom tower, alliance city", user.getId());
                Assertion.isFalse(targetNode.isAllianceCity(), RPCErrorType.ErrorSTWarTroopLimit3,
                        "user %d is join stwar, not allowed to attack kingdom tower, alliance city", user.getId());
            }
            // 1服打2服
            // 1服未飞的玩家不能进攻已经飞到2服后留下的城堡
            // 2服未飞的玩家不能进攻已经飞到1服后留下的城堡
            if (targetNode.isCity()) {
                UserInfo targetUser = AccountService.instance.getUserInfo(targetNode.getUserId());
                if (targetUser.getFromServerId() == ConstantConfig.server_id) {
                    Assertion.isFalse(targetUser.isJumpedCrossWar(), RPCErrorType.ErrorCanNotGoToOtherWorld, "target user %d is join stwar, not allowed to attack",
                            targetNode.getUserId());
                }
            }
        }

        if (!user.isLocalUser()) { // 时空结束后,不允许继续派兵
            boolean ok = (spaceWar != null && spaceWar.getStartTime() <= Time.nowLong() && Time.nowLong() <= spaceWar.getFinishTime())
                    || (carnivalWar != null && carnivalWar.getStartTime() <= Time.nowLong() && Time.nowLong() <= carnivalWar.getFinishTime());
            if (!ok) {
                Assertion.isTrue(spaceWar == null, RPCErrorType.ErrorDataError, "user %d stwar start march error", user.getId());
                Assertion.isTrue(carnivalWar == null, RPCErrorType.ErrorDataError, "user %d carnivalWar start march error", user.getId());
                Assertion.isTrue(false, RPCErrorType.ErrorDataError, "user %d stwar or carnivalWar march error", user.getId());
            }
        }

        if (!portalAttack) {
            if (marchType != MarchType.farmHighEnergeOre && marchType != MarchType.UraniumMonster) { //高能矿采集有单独判断
                TroopService.instance.checkTroopQueue(user);
            }
        }
        switch (marchType) {
        case attack:
            if (portalAttack) {
                TroopService.instance.startPortalAttack(user, destination);
            } else {
                if (targetNode.isActivityNpc()) {
                    TroopService.instance.startAttackActMonsterMarch(user, list, fighterId, destination);
                } else {
                    TroopService.instance.startAttackMarch(user, list, fighterId, destination);
                }
            }
            break;
        case attackAllianceNpc:
            TroopService.instance.startAttackAlianceBossMarch(user, list, fighterId, destination);
            break;
        case npc:
            if (targetNode.isActivityNpc()) {
                TroopService.instance.startAttackActMonsterMarch(user, list, fighterId, destination);
            } else {
                TroopService.instance.startMonsterMarch(user, list, fighterId, destination, request.automaticKillMonsterIndex == null ? 0 : request.automaticKillMonsterIndex);
            }
            break;
        case visitNpc:
            TroopService.instance.startVisitNpcMarch(user, destination);
            break;
        case farm:
            TroopService.instance.startFarmMartch(user, list, fighterId, destination);
            break;
        case transport:
            List<Integer> goods = request.goods;
            TroopService.instance.startTransportMartch(user, goods, destination);
            break;
        case reinforce:
            TroopService.instance.startReinforceMartch(user, list, fighterId, destination);
            break;
        case spy:
            TroopService.instance.startSpyMartch(user, destination);
            break;
        case rally:
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAttackAllianceBuilding1, "user %d not join alliance for rally troop", user.getId());
            AllianceRallyService.instance.startRally(user, list, fighterId, destination, request.rallyDuration);
            break;
        case joinRally:
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAttackAllianceBuilding1, "user %d not join alliance for join rally troop", user.getId());
            AllianceRallyService.instance.startJoinRallyMarch(user, list, fighterId, destination, request.rallyLeaderTroopId);
            break;
        case attackActMonster:
            TroopService.instance.startAttackActMonsterMarch(user, list, fighterId, destination);
            break;
        case challengeNpc4:
            TroopService.instance.startChallengeNpc4(user, list, fighterId, destination);
            break;
        case attackWaterMonster:
            TroopService.instance.startAttackWaterMonsterMarch(user, list, fighterId, destination);
            break;
        case attackNpc6:
            TroopService.instance.startAttackNpc6March(user, list, fighterId, destination);
            break;
        case remKill:
            int count = request.count != null && request.count.intValue() != 0 ? request.count.intValue() : 2;
            Assertion.isTrue(count >= 1 && count <= 2, "remkill count error! count=%s", count);
            TroopService.instance.startAttackRemKillMarch(user, list, fighterId, destination, request.remKillGid, request.remKillLevel, count);
            break;
        case unlockHighEnergeOre:
            TroopService.instance.startUnlockHighEnergeOreMarch(user, list, fighterId, destination, request.highEnergeOreLevel);
            break;
        case farmHighEnergeOre:
            TroopService.instance.startFarmHighEnergeOreMarch(user, list, fighterId, destination, request.highEnergeOreLevel);
            break;
        //        case attackSummonMonster:
        //            TroopService.instance.startAttackSummonMonsterMarch(user, list, destination);
        //            break;
        case treasure:
            TroopService.instance.startTreasureMarch(user, list, fighterId, destination);
            break;
        case attackPveChapter:
            TroopService.instance.startAttackPveChapterMarch(user, list, fighterId, destination);
            break;
        case attackWorldBoss:
        case attackWorldBossNew:
            TroopService.instance.startAttackWorldBossMarch(user, list, fighterId, destination, marchType);
            break;
        case UraniumMonster:
        	TroopService.instance.startAttackUraniumMonsterMarch(user, list, fighterId, destination, marchType, request.count);
        	break;
        default:
            break;
        }
        UserStatisticService.instance.recordUserStat(user.getId(), UserBattleStatType.startmarch);
        UserSwitchService.instance.refreshSwitch(user);
    }

    private void chkAttRalJoinRalAllianceBuilding(MarchType marchType, UserInfo user, MapNode targetNode, List<Integer> list, Long fighterId, boolean joinRallyNeedChk) {
        if(user.getFromServerId()==ConstantConfig.server_id && (GSService.instance.isCNGroup(ConstantConfig.server_id) || ConstantConfig.taiqiCN)
                && (targetNode.isAllianceBuildingNeedChk() || joinRallyNeedChk)
                && (marchType == MarchType.rally || marchType == MarchType.attack || marchType == MarchType.joinRally)){

            if( ValveManager.instance.isOpenAttackFlagChk() ) {
                //2022.10.17 增加了mainCityLv的验证
                //2022.10.31 和战力检查使用相同的开关设置
                chkCityLvAttackLimit(user, targetNode);
                //原来的战力验证不动
                chkSoldierPowerAttackLimit(user, targetNode, list, fighterId);
            }
        }
    }

    private boolean isJoinRallyNeedChk(RPCStartMarch.Request request, MarchType marchType, UserInfo user, long destination, MapNode targetNode) {
        if(marchType == MarchType.joinRally) {
            MapNode toCityNode = MapNodeManager.getInstance().getMapNodeRead(destination);
            if (!toCityNode.isCity()) {
                throw RPCExceptions.unknow();
            }
            TroopInfo leaderTroop = TroopService.instance.getTroopInfo(targetNode.getUserId(), request.rallyLeaderTroopId);
            Assertion.notNull(leaderTroop, RPCErrorType.ErrorDataError, "rally troop %d not exists", request.rallyLeaderTroopId);

            MapNode realTargetNode = MapNodeManager.getInstance().getMapNodeRead(leaderTroop.getRallyNodeId());
            if(realTargetNode !=null && realTargetNode.isAllianceBuildingNeedChk()) {
                LoggerService.debug("enter join rally to alliance building node chk uid:{}, username :{}, marchType : {}", user.getId(), user.getName(), marchType);
                return true;
            }
        }
        return false;
    }

    private void chkCityLvAttackLimit(UserInfo user, MapNode targetNode) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        int cityLv = wu!=null? wu.getCityLevel():0;
        int limitMinCityLv = GlobalConf.instance.getMiniCityLvCanAttackBuilding();

        Assertion.isTrue(cityLv >= limitMinCityLv, RPCErrorType.ErrorLimitedCityLvAttack,
                "user %d attack %d need city lv %d, user's city lv is :%d", user.getId(), targetNode.getId(), limitMinCityLv, wu!=null?wu.getCityLevel():-1);
    }

    private void chkSoldierPowerAttackLimit(UserInfo user, MapNode targetNode, List<Integer> list, Long fighterId) {
        int limitSoldierPower = GlobalConf.instance.getMiniPowerCanAttackBuilding();
        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(list);
        int warriorPower = WarriorConfManager.getInstance().getWarriorPowerWithoutTitanAndFighter(soldierMap);
        List<Titan> titans = TitanService.instance.getTitans(user.getId());
        for(Titan titan : titans) {
            if(soldierMap.containsKey(titan.getGid())) {
                warriorPower += TitanService.instance.getTitanPower(titan);
            }
        }
        if (fighterId != null) {
            Fighter fighter = FighterService.instance.getUserFighterById(user.getId(), fighterId);
            if (fighter != null && fighter.isActive() && soldierMap.containsKey(fighter.getGid())) {
                warriorPower += FighterService.instance.getFighterPower(fighter);
            }
        }

        Assertion.isTrue(warriorPower >= limitSoldierPower, RPCErrorType.ErrorLimitedAttack,
                "user %d attack %d need soldier power %d, user's soldier power is :%d", user.getId(), targetNode.getId(), limitSoldierPower, warriorPower);

    }
    @RPCMethodAnnotation(noReturn = true)
    public void watchBattle(RequestContext context, RPCWatchBattle.Request request) {
        long nodeId = MapNode.toId(request.x, request.y);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        Battle battle = WorldBattleManager.getInstance().getBattleRead(mapNode.getBattleId());

        Assertion.isTrue(mapNode.isInBattle() && battle != null, RPCErrorType.ErrorNodeBattleFinished, "node " + nodeId + " not in battle status");
        Assertion.isTrue(battle.getFinishTime() > Time.nowLong(), RPCErrorType.ErrorDataError, "battle " + mapNode.getBattleId() + " is finished");
        BattleService.instance.watchBattle(context.getUser().getId(), mapNode);
    }

    @RPCMethodAnnotation
    public void unwatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        long nodeId = MapNode.toId(request.x, request.y);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (mapNode.isInBattle()) {
            BattleService.instance.unwatchBattle(context.getUser().getId(), mapNode.getBattleId());
        }
    }

    @RPCMethodAnnotation
    public void moveCity(RequestContext context, RPCMoveCity.Request request) {
        UserInfo user = context.getUser();
        long moveTo = MapNode.toId(request.x, request.y);
        FrequencyManager.checkFreq(moveTo,GlobalType.mapCity.id(), user.getId());

        if (request.isTerritory != null && request.isTerritory) {
            String params = Joiner.on(",").join(request.x, request.y);
            ItemService.instance.useItem(user, false, GlobalType.itemMoveCityAlliance.id(), 0, params);
        } else {
            if (request.useMojo) {
                Reward cost = new Reward(GlobalType.mojo, GlobalConf.instance.getTeleportCost());
                RewardService.getInstance().pay(user, cost);

                WorldMapManager.instance.advanceMoveCity(user.getId(), request.serverId, moveTo);
            } else {
                if (request.serverId == null) {
                    request.serverId = ConstantConfig.server_id;
                }
                String params = Joiner.on(",").join(request.x, request.y, request.serverId);
                ItemService.instance.useItem(user, false, GlobalType.itemMoveCityAdvance.id(), 0, params);
            }
        }
    }

    @RPCMethodAnnotation
    public void recallMnarch(RequestContext context, RPCRecallMarch.Request request) {
        UserInfo user = context.getUser();
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(user.getId(), request.troopId);
        if (troopInfo == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        //临时的解决方案，因为troopInfo仍然会带来脏数据，等后续wao比较完整的解决方案
        MapNodeManager.getInstance().lockNodes(new Long(troopInfo.getFromNodeId()), new Long(troopInfo.getToNodeId()));

        MapNode toNode = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());

        if (troopInfo.getStatus() == TroopStatus.stay) {
            Assertion.isFalse(toNode.isInBattle(), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is in battle", troopInfo.getUserId(), troopInfo.getId());
            TroopService.instance.recallMarch(user.getId(), request.troopId);

        } else {
            ItemService.instance.useItem(context.getUser(), request.useMojo, GlobalType.itemRecall.id(), 0, request.troopId);
        }
    }

    @RPCMethodAnnotation
    public void dismissRally(RequestContext context, RPCDismissRally.Request request) {
        AllianceRallyService.instance.dismissRally(context.getUser(), request.troopId);
    }

    @RPCMethodAnnotation
    public void speedUpMarch(RequestContext context, RPCSpeedUpMarch.Request request) {
        ItemService.instance.useItem(context.getUser(), false, request.gid, request.level, request.troopId);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetUserInfo.Response getUserInfo(RequestContext context, RPCGetUserInfo.Request request) {
        int userServerId = GameStorageManager.getInstance().getUserServerId(request.userId);
        if (userServerId != ConstantConfig.server_id) {
            request.fromServerId = null;
            RPCGetUserInfo.Response msg = GSService.instance.tryForwardRequestByUserId(request.userId, request, RPCGetUserInfo.Response.class);
            return msg;
        } else {
            final UserInfo user = AccountService.instance.getUserInfo(request.userId);
            RPCGetUserInfo.Response msg = new RPCGetUserInfo.Response();
            final ViewUserSimple vus = ViewService.instance.createUserInfoView(user.getId());
            vus.signature = AccountExtService.instance.getSignature(user.getId());
            vus.anonymousSendPackageGift = AccountExtService.instance.getAnonymousSendPackageGift(user.getId());
            if (AlliBattleService.instance.isOpenAlliBattle() || (AllianceRaidService.isServerOpenRaid() && AllianceRaidService.instance.isOpenAlliRaid())) {
                vus.militaryLevel = user.getMilitaryLevel();
                vus.militaryXp = user.getMilitaryXp();
            } else {
                vus.militaryLevel = -1;
                vus.militaryXp = 0;
            }
            UserBattleStatistic statistic = UserStatisticService.instance.getBattleStatByUid(user.getId());
            UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
            vus.troopPower = ups.getTroop();
            vus.killed = statistic.getKillCount();
            vus.dead = statistic.getDeathCount();
//            long nodeId = user.getCityNodeId();
            if (request.needXY != null && request.needXY) {
                long nodeId = user.getCityNodeId();
                vus.x = MapNode.idToX(nodeId);
                vus.y = MapNode.idToY(nodeId);
            }
            msg.simple = vus;
            if (context.getUser() != null) {
                msg.topics.addAll(ChatService.instance.getTopicsByUserId(user.getId(), context.getUser().getId()));
            }
            List<Long> wearEquipIds = EquipService.instance.getWearEquipIds(user.getId());
            for (long equipId : wearEquipIds) {
                EquipInfo equip = EquipService.instance.findById(user.getId(), equipId);
                if (equip != null) {
                    msg.wears.add(equip.getGid());
                    msg.wears.add(equip.getLevel());
                }
            }
            msg.achieves = UserAchieveService.instance.createAchieveViewList(user.getId(), true);
            msg.badgeBuffs = UserBadgeBuffService.instance.getBadgeBuffViews(user.getId());
            msg.luxury = DecorateService.instance.getDecorateLuxury(user.getId());
            UserInfo requestUser = context.getUser();
            if (!StringUtils.isEmpty(vus.signature) && user.getLanguage() != GameLanguage.zh_CN && requestUser != null
                    && requestUser.getLanguage() == GameLanguage.zh_CN) {
                if (SystemConfigService.instance.isForceForbiddenCN()) {
                    vus.signature = "";
                } else if (SystemConfigService.instance.isForceTranslateCN()) {
                    final String signature = vus.signature;
                    String transText = CamelCloudTranslator.instance.doTranslate(user.getId(), GameLanguage.zh_CN, ConstantConfig.server_id, 0,
                            TranslatorTextType.Signature.id(), vus.signature, user.getLanguage(), true);
                    if (!StringUtils.isEmpty(transText)) {
                        vus.signature = transText;
                    } else {
                        vus.signature = "";
                        RequestContext.addOutLinkEvent(new ScheduleEvent() {
                            @Override
                            public void exec() {
                                /**
                                 * 相当于做一遍翻译，保存在缓存里面
                                 * 不直接使用这个的原因是怕调用外部翻译接口卡死导致游戏逻辑出现问题
                                 * 同时这个方法有可能会涉及到某些远程调用，用事件回调之类的有可能出错
                                 */
                                CamelCloudTranslator.instance.doTranslate(user.getId(), GameLanguage.zh_CN, ConstantConfig.server_id, 0,
                                        TranslatorTextType.Signature.id(), signature, user.getLanguage(), false);
                            }
                        });
                    }
                }
            }
            return msg;
        }
    }

    @RPCMethodAnnotation
    public RPCGetSimpleFarmInfo.Response getSimpleFarmInfo(RequestContext context, RPCGetSimpleFarmInfo.Request request) {
        if (request.serverId != ConstantConfig.server_id) {
            RPCGetSimpleFarmInfo.Response msg = GSService.instance.tryForwardRequest(request.serverId, request, RPCGetSimpleFarmInfo.Response.class);
            return msg;
        } else {
            RPCGetSimpleFarmInfo.Response msg = new RPCGetSimpleFarmInfo.Response();
            // FarmService.instance.refresh(request.nodeId);
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(request.nodeId);
            if (mapNode.isTreasureNode()) {
                TreasureNode node = (TreasureNode) mapNode;
                for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                    ViewFarmInfoItem item = new ViewFarmInfoItem();
                    item.soldierCount = troopInfo.getTotalSoldierPop();
                    item.soldierLoad = TroopService.instance.getTroopLoad(troopInfo);
                    item.farmedCount = TreasureService.instance.getFarmedResource(troopInfo, node);
                    item.addSpeed = 0;
                    item.user = ViewService.instance.createSimpleUserInfoView(troopInfo.getUserId());
                }
                msg.leftCount = TreasureService.instance.getLeftResource(node);
                if (!node.getDefendTroops().isEmpty()) {
                    msg.addSpeed = 0;
                    WorldUser user = WorldUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                    if (node.getDefendTroops().size() == 1) {
                        msg.userName = user.getName();
                    }
                    if (user.hasAlliance()) {
                        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                        msg.allianceShortName = alliance.getShortName();
                    }
                }
            } else {
                Assertion.isTrue(mapNode.isResourceNode(), RPCErrorType.ErrorDataError, "");

                ResourceNode node = (ResourceNode) mapNode;
                ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(request.nodeId);
                if (nodeInfo == null) {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
                if (GlobalType.isSuperResourceNode(nodeInfo.getNodeGid()) && nodeInfo.isRecovering()) {
                    msg.recoverTime = Math.max(0, nodeInfo.getRecoverTime() - Time.nowInt());
                } else {
                    msg.leftCount = FarmService.instance.getLeftResource(node);
                }
                if (!node.getDefendTroops().isEmpty()) {
                    msg.addSpeed = 0;
                    for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                        int nodeFarmSpeed = (int) FarmService.instance.getResourceNodeFarmSpeed(troopInfo, node);
                        UserInfo troopUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
                        msg.addSpeed += (int) (nodeFarmSpeed * FarmService.instance.getFarmSpeedAddRate(troopInfo, node)
                                * FarmService.instance.getFarmSpeedBaseRate(troopUser));
                    }
                    WorldUser user = WorldUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                    if (node.getDefendTroops().size() == 1) {
                        msg.userName = user.getName();
                    }
                    if (user.hasAlliance()) {
                        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                        msg.allianceShortName = alliance.getShortName();
                    }
                }
                if (msg.leftCount != null && msg.leftCount == 0 && !node.isRecovering()) {
                    LoggerService.error("found empty resource node {}", node.getId());
                    FarmService.instance.refresh(node.getId());
                }
            }
            return msg;
        }
    }

    @RPCMethodAnnotation
    public RPCGetFarmInfo.Response getFarmInfo(RequestContext context, RPCGetFarmInfo.Request request) {
        UserInfo userInfo = context.getUser();
        ViewFarmInfo farmInfo = new ViewFarmInfo();

        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(request.nodeId);
        if (mapNode.isTreasureNode()) {
            TreasureNode node = (TreasureNode) mapNode;
            farmInfo.leftCount = TreasureService.instance.getLeftResource(node);
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(node.getAllianceId());
            ViewAlliance allianceView = ViewService.instance.createAllianceSimplestView(alliance);
            farmInfo.alliances.add(allianceView);
            for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                ViewFarmInfoItem item = new ViewFarmInfoItem();
                item.soldierCount = troopInfo.getTotalSoldierPop();
                item.soldierLoad = TroopService.instance.getTroopLoad(troopInfo);
                item.farmedCount = TreasureService.instance.getFarmedResource(troopInfo, node);
                item.addSpeed = 0;
                item.user = ViewService.instance.createSimpleUserInfoView(troopInfo.getUserId());
                farmInfo.items.add(item);
            }
        } else {
            Assertion.isTrue(mapNode.isResourceNode(), RPCErrorType.ErrorDataError, "map node %d is not resource node", request.nodeId);
            ResourceNode node = (ResourceNode) mapNode;

            // FarmService.instance.refresh(node.getId()); // 有点粗爆
            ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(node.getId());

            if (GlobalType.isSuperResourceNode(node.getGid()) && nodeInfo.isRecovering()) {
                farmInfo.recoverTime = Math.max(0, nodeInfo.getRecoverTime() - Time.nowInt());
            } else {
                farmInfo.leftCount = FarmService.instance.getLeftResource(node);
            }

            List<Long> allianceIds = TerritoryManager.instance.getAllianceIdsOfMapNode(node.getId(), false);
            for (long allianceId : allianceIds) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                ViewAlliance allianceView = ViewService.instance.createAllianceSimplestView(alliance);
                farmInfo.alliances.add(allianceView);

                if (farmInfo.tax == null) {
                    farmInfo.tax = Lists.newArrayList();
                }
                farmInfo.tax.add(allianceId);
                farmInfo.tax.add(AllianceService.instance.getTaxRatePercent(userInfo.getAllianceId(), alliance.getId()));
            }
            for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                ViewFarmInfoItem item = new ViewFarmInfoItem();

                if (GlobalType.isSuperResourceNode(node.getGid())) {
                    item.soldierCount = troopInfo.getTotalSoldierPop();
                    item.soldierLoad = TroopService.instance.getTroopLoad(troopInfo);
                }
                item.farmedCount = FarmService.instance.getFarmedResource(troopInfo);
                int nodeFarmSpeed = (int) (FarmService.instance.getResourceNodeFarmSpeed(troopInfo, node));
                item.addSpeed = (int) (nodeFarmSpeed * FarmService.instance.getFarmSpeedAddRate(troopInfo, node)
                        * FarmService.instance.getFarmSpeedBaseRate(userInfo));
                item.user = ViewService.instance.createSimpleUserInfoView(troopInfo.getUserId());
                farmInfo.items.add(item);
            }
        }
        RPCGetFarmInfo.Response msg = new RPCGetFarmInfo.Response();
        msg.farmInfo = farmInfo;
        return msg;
    }
    
    @RPCMethodAnnotation
    public RPCGetBuffBuildingInfo.Response getBuffBuildingInfo(RequestContext context, RPCGetBuffBuildingInfo.Request request) {
        ViewBuffBuildingInfo buffBuildingInfo = new ViewBuffBuildingInfo();

        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(request.nodeId);
        
        Assertion.isTrue(mapNode.isBuffBuildingNode(), RPCErrorType.ErrorDataError, "map node %d is not buffBuilding node", request.nodeId);
        BuffBuildingNode node = (BuffBuildingNode) mapNode;

        List<Long> allianceIds = TerritoryManager.instance.getAllianceIdsOfMapNode(node.getId(), false);
        for (long allianceId : allianceIds) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            ViewAlliance allianceView = ViewService.instance.createAllianceSimplestView(alliance);
            buffBuildingInfo.alliances.add(allianceView);
        }
        RPCGetBuffBuildingInfo.Response msg = new RPCGetBuffBuildingInfo.Response();
        msg.buffBuildingInfo = buffBuildingInfo;
        return msg;
    }

    @RPCMethodAnnotation
    public RPCSendBackReinforce.Response sendBackReinforce(RequestContext context, RPCSendBackReinforce.Request request) {
        UserInfo user = context.getUser();
        MapNode city = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();

        long troopId = request.troopId;
        Long userId = city.getDefendTroops().get(troopId);
        if(userId != null){
            MapNodeManager.getInstance().lockAllRelatedNodesForRecallTroop(userId, troopId);
            TroopService.instance.sendBackMarch(userId, troopId, MarchTimeType.Calc);
            List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
            result = CityService.instance.getReinforceTroops(user);
            msg.reinforce = result; 
        }
        return msg;
    }

    @RPCMethodAnnotation
    public void sendBackRally(RequestContext context, RPCSendBackRally.Request request) {
        long troopId = request.troopId;
        UserInfo user = context.getUser();
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troops) {
            if (troopInfo.isRallyLeader()) {
                MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getRallyNodeId());
                if (targetNode.getRallyingTroops().containsKey(troopId)) {
                    long userId = targetNode.getRallyingTroops().get(troopId);
                    TroopService.instance.sendBackRally(TroopService.instance.getTroopInfo(userId, troopId));
                }
            }
        }
    }

    @RPCMethodAnnotation
    public void doWorldBuildingOperation(RequestContext context, RPCWorldBuildingOperation.Request request) {
        int gid = request.nodeType;
        if (!GlobalType.isAllianceBuilding(gid)) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        UserInfo user = context.getUser();
        if (!user.hasAlliance()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        AllianceBuildingInfo building = null;
        if (request.type != BuildingOperationType.create) {
            building = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), request.id);
        }

        switch (request.type) {
        case create:
            if (gid == GlobalType.mapAllianceFlag.id()) {
                Assertion.isFalse(AllianceBossService.instance.allianceBossCanView(user.getAllianceId()), RPCErrorType.ErrorAllianceBoss, "alliance is in bosswar allianceId:%d,userId:%d", user
                        .getAllianceId(), user.getId());
            }

            if (gid == GlobalType.mapAllianceFlag.id()) {
                Assertion.isTrue(AllianceService.instance.getBuildAlliFlagTimeLeft(user.getAllianceId()) == 0, RPCErrorType.ErrorDataError,
                        "user %d alliance %d next build flag cd exists", user.getId(), user.getAllianceId());
                AllianceBuildingService.instance.payAllianceFlag(user, request.useMojo);
            }

            if (gid == GlobalType.mapAlliancePortalGate.id()) {
                AllianceBuildingService.instance.payAlliancePortalGate(user, request.useMojo);
            }
            
            if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
                building = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), request.nodeType);
                Assertion.notNull(building, RPCErrorType.ErrorDataError, "alliance %d haven't got honour building gid [%d] id [%d]", 
                        user.getAllianceId(), gid, request.id);
            }

            AllianceBuildingService.instance.createBuilding(gid, user.getAllianceId(), MapNode.toId(request.x, request.y), user.getId());
            break;
        case outfire:
            AllianceBuildingService.instance.outfire(user, request.useMojo, request.useAlliancePoint, request.id);
            break;
        case restoreHp:
            AllianceBuildingService.instance.restoreHp(user, request.useMojo, request.useAlliancePoint, request.id);
            break;
        case demolish:
            Assertion.notNull(building, RPCErrorType.ErrorDataError, "user %d alliance building %d is null", user.getId(), request.id);
            AllianceBuildingService.instance.demolish(user.getId(), building);
            break;

        case upgrade:
            Assertion.notNull(building, RPCErrorType.ErrorDataError, "user %d alliance building %d is null", user.getId(), request.id);            
            AllianceBuildingService.instance.upgrade(user.getId(), building);
            break;
        default:
            throw RPCExceptions.unknow();
        }
    }

    @RPCMethodAnnotation
    public RPCRetreatBattle.Response retreatInBattle(RequestContext context, RPCRetreatBattle.Request request) {
        UserInfo userInfo = context.getUser();
        ItemService.instance.useItem(userInfo, request.useMojo, GlobalType.itemWithdrawalCard.id(), 0);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(MapNode.getMapNodeByBattleId(request.battleId));
        Battle battle = WorldBattleManager.getInstance().getBattleRead(request.battleId);
        if (!mapNode.isInBattle() || battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (Time.nowLong() > battle.getFinishTime()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        Assertion.isTrue(Time.nowLong() - battle.getStartTime() >= GlobalConf.instance.getRetreatAbleTimeLong(), RPCErrorType.ErrorNotInRetreatAbleTime, "");
        return BattleService.instance.startRetreatBattle(battle, mapNode, userInfo.getId());
    }

    @RPCMethodAnnotation
    public RPCGetBattleReport.Response getBattleReport(RequestContext context, RPCGetBattleReport.Request request) {
        Assertion.isTrue(request.id != BattleReport.NO_REPORT, RPCErrorType.ErrorQuickFightNoBattleReport, "battle report %d is quick fight", request.id);
        RPCGetBattleReport.Response response = new RPCGetBattleReport.Response();
        BattleReport battleReport = BattleService.instance.getBattleReport(request.id);

        Assertion.notNull(battleReport, RPCErrorType.ErrorBattleRecordExpired, "battle report %d expired", request.id);
        BattleData data = null;
        try {
            data = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
        } catch (IOException e) {
            throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
        }
        response.battleReport = data;
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetNpcInfo.Response getNpcInfo(RequestContext context, RPCGetNpcInfo.Request request) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(request.nodeId);
        if (!mapNode.isNpc() && !mapNode.isActivityNpc()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        RPCGetNpcInfo.Response response = new RPCGetNpcInfo.Response();
        response.npcInfo = new ViewNpcInfo();
        List<Long> allianceIds = TerritoryManager.instance.getAllianceIdsOfMapNode(mapNode.getId(), false);
        for (long allianceId : allianceIds) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            ViewAlliance allianceView = ViewService.instance.createAllianceSimplestView(alliance);
            response.npcInfo.alliances.add(allianceView);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetReinforceTroop.Response getReinforceTroop(RequestContext context, RPCGetReinforceTroop.Request request) {
        RPCGetReinforceTroop.Response response = new RPCGetReinforceTroop.Response();
        MapNode city = MapNodeManager.getInstance().getMapNodeRead(context.getUser().getCityNodeId());
        for (TroopInfo t : TroopService.instance.getDefendTroopList(city.getId())) {
            response.troops.add(ViewService.instance.createTroopView(t));
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetKingdomWarDefendTroops.Response getDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
        RPCGetKingdomWarDefendTroops.Response response = new RPCGetKingdomWarDefendTroops.Response();
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(request.nodeId);
        if (node.getDefendTroops().size() > 0) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getMapNodeAlliance(node);
            if (alliance != null) {
                response.alliance = ViewService.instance.createAllianceSimplestView(alliance);
            }
            if (BattleService.instance.isEnemy(context.getUser().getId(), node)) {
                response.user = ViewService.instance.createSimplestUserInfoView(node.getFirstDefenceUser());
            } else {
                response.troops = new ArrayList<ViewTroop>();
                for (TroopInfo troop : TroopService.instance.getDefendTroopList(node.getId())) {
                    response.troops.add(ViewService.instance.createTroopView(troop));
                }
            }
        }

        if (node.getType() != GlobalType.mapAllianceStronghold && node.getType() != GlobalType.mapAlliancePortalGate && node.getType() != GlobalType.mapAlliancePortalTower && node
                .getType() != GlobalType.mapAlliAltar) {
            response.maxReinforceNum = TroopService.instance.getReforcementSoliderMaxCount(node, null);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetMarchTroopInfo.Response getMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
        RPCGetMarchTroopInfo.Response response = new RPCGetMarchTroopInfo.Response();
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(context.getUser().getId(), request.troopId);
        Map<Integer, Integer> soldiers = troopInfo.getSoldiers();
        if (troopInfo.isRallyLeader()) {
            for (TroopInfo partnerTroop : AllianceRallyService.instance.getPartnerTroops(troopInfo)) {
                soldiers = GameUtility.add(soldiers, partnerTroop.getSoldiers());
            }
        }
        response.soldiers = GameUtility.convertMapToIntList(soldiers);
        return response;
    }

    @RPCMethodAnnotation
    public RPCFindNode.Response findNode(RequestContext context, RPCFindNode.Request request) {
        UserInfo user = context.getUser();
        MapNode mapNode = null;
        if (request.nodeGid == GlobalType.mapNpc4.getId()) { //npc4只用在任务引导里面，做一个特殊处理
            mapNode = WorldMapManager.instance.findNearestNode(user.getCityNodeId(), GlobalType.mapNpc4, 0, 10, 3);
        }else if(request.nodeGid == GlobalType.mapHighEnergeOreMine.getId()){
            mapNode = WorldMapManager.instance.findNearestNodeWithLog(user.getId(), user.getCityNodeId(), GlobalType.mapHighEnergeOreMine, 0, 10, 4);
        }
        else if (GlobalType.isActivityNpc(request.nodeGid)) {
            GlobalType type = GlobalType.get(request.nodeGid);
            int minLevel = request.minLevel == null ? request.level : request.minLevel;
            int maxLevel = request.level;
            if (request.fullHp != null && request.fullHp) {
                mapNode = WorldMapManager.instance.findActivityMonsterFullHpNodes(user.getCityNodeId(), type, minLevel, maxLevel);
            } else {
                mapNode = WorldMapManager.instance.findActivityMonsterNodes(user.getCityNodeId(), type, minLevel, maxLevel);
            }
        } else if(request.nodeGid == GlobalType.mapUraniumMonster.getId()){
        	mapNode = WorldMapManager.instance.findUraniumMonsterNode(user);
        }
        else {
            // 以前的实现要求vip等级，现在全部去掉了  by zhanghua 2019.04.15
            //            if (!GlobalType.isArtifactBoss(request.nodeGid)) {
            //                UserVip vip = UserVipService.instance.find(user.getId());
            //                Assertion.isTrue(CityBuffService.instance.isVipActive(user.getId()), RPCErrorType.ErrorDataError, "user %d vip not actived , cannot search",
            //                        user.getId());
            //                Assertion.isTrue(vip.getLevel() >= GlobalConf.instance.getFindNodeMinVipLevel(), RPCErrorType.ErrorDataError, "Vip level must greater than %d",
            //                        GlobalConf.instance.getFindNodeMinVipLevel());
            //            }

            GlobalType type = GlobalType.get(request.nodeGid);
            if (request.minLevel == null) {
                request.minLevel = request.level;
            }
            int step = 2;
            if (type == GlobalType.mapNpc1) {
                step = 1;
            }
            if (type == GlobalType.mapNpc1 && request.level <= 14 && request.level <= NpcService.instance.getMaxOpenMonsterLevel()) { // 小于等于15级的野怪，附近找不到则生成一个
                if (NpcService.instance.needLowNpc(user, request.level)) {
                    long nodeId = createLess15LevelMonster(user, request.level, type.id());
                    if (nodeId != -1 && WorldMapRegionManager.instance.isNodeRegionOpen(nodeId)) {
                        RPCFindNode.Response response = new RPCFindNode.Response();
                        response.x = MapNode.idToX(nodeId);
                        response.y = MapNode.idToY(nodeId);
                        return response;
                    }
                }
            }
            mapNode = WorldMapManager.instance.findNearestNodeWithLog(user.getId(), user.getCityNodeId(), type, request.minLevel, request.level, step);
        }
        if (mapNode == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorCanNotFoundNode);
        } else {
            RPCFindNode.Response response = new RPCFindNode.Response();
            response.x = mapNode.x();
            response.y = mapNode.y();
            return response;
        }
    }

    @RPCMethodAnnotation
    public RPCGetServerMapData.Response getServerMapData(RequestContext context, RPCGetServerMapData.Request request) {
    	UserInfo user = context.getUser();
        RPCGetServerMapData.Response response = new RPCGetServerMapData.Response();
        response.server = GSService.instance.getServerMapDataList();
        response.star = GSService.instance.getStarMapDataList(user);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryRemKillDetails.Response queryRemKillDetails(RequestContext context, RPCQueryRemKillDetails.Request request) {
        UserInfo user = context.getUser();
        UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
        if (!Time.isSameDay(Time.nowLong(), pve.getRemKillLastRefreshTime() * Time.Second)) {
            pve.refreshRemKill();
            NpcService.instance.update(pve);
        }
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        List<ViewRemKillDetail> data = Lists.newArrayList();
        for (RemKillBaseConf conf : ConfigManager.getInstance().getRemKillBaseConfMap().values()) {
            ViewRemKillDetail detail = new ViewRemKillDetail();
            detail.gid = conf.getGid();
            detail.max = conf.getCount();
            detail.left = Math.max(0, conf.getCount() - pve.getRemKillTimes(conf.getGid()));
            detail.unlock = conf.getLevelMin() <= cityLevel && cityLevel <= conf.getLevelMax();
            detail.lastLevel = pve.getRemkillLastLevel(conf.getGid());
            data.add(detail);
        }

        RPCQueryRemKillDetails.Response response = new RPCQueryRemKillDetails.Response();
        response.max = GlobalConf.instance.getRemKillTimes();
        response.left = Math.max(0, GlobalConf.instance.getRemKillTimes() - pve.getRemKillTodayTimes());
        response.data = data;
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryHighEnergeOreDetails.Response queryHighEnergeOreDetails(RequestContext context, RPCQueryHighEnergeOreDetails.Request request) {
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        RPCQueryHighEnergeOreDetails.Response response = new RPCQueryHighEnergeOreDetails.Response();
        
        if (cityLevel < GlobalConf.instance.getHighEnergeOreOpenLevel()) {
            response.openLevel = -1;
            response.leftFarmTime = GlobalConf.instance.getHighEnergeOreFarmTime();
        } else {
            TroopInfo farmTroop = null;
            TroopInfo unlockTroop = null;
            for (TroopInfo t : TroopService.instance.getTroopInfoList(user.getId())) {
                if (t.getMarchType() == MarchType.farmHighEnergeOre) {
                    farmTroop = t;
                    break;
                } else if (t.getMarchType() == MarchType.unlockHighEnergeOre) {
                    unlockTroop = t;
                    break;
                }
            }

            if (farmTroop != null && farmTroop.getStatus() == TroopStatus.stay) {
                FarmService.instance.startFarmHighEnergeOre(farmTroop);
                response.isFarming = true;
            }

            UserHighEnergeOre userHighEnergeOre = FarmService.instance.getAndRefreshUserHighEnergeOre(user.getId());
            response.openLevel = userHighEnergeOre.getOpenLevel();
            response.leftFarmTime = Math.max(0, GlobalConf.instance.getHighEnergeOreFarmTime() - userHighEnergeOre.getFarmTime());

            if (farmTroop != null) {
                if (farmTroop.getToNodeId() == request.nodeId) {
                    if (response.isFarming != null && response.isFarming) {
                        response.farmingLevel = farmTroop.getHighEnergeOreLevel();
                        response.farmedCount = farmTroop.getResource(GlobalType.highEnergeOre.getId());
                    } else {
                        response.marchingFarmLevel = farmTroop.getHighEnergeOreLevel();
                    }
                }
            } else if (unlockTroop != null && unlockTroop.getToNodeId() == request.nodeId) {
                response.marchingUnlockLevel = unlockTroop.getHighEnergeOreLevel();
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCFindPve.Response findPve(RequestContext context, RPCFindPve.Request request) {
        long destNodeId = UserPveChapterService.instance.findPve(context.getUser());

        RPCFindPve.Response resp = new RPCFindPve.Response();
        resp.x = MapNode.idToX(destNodeId);
        resp.y = MapNode.idToY(destNodeId);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardPve.Response rewardPve(RequestContext context, RPCRewardPve.Request request) {
        UserInfo user = context.getUser();

        List<Reward> r = Lists.newArrayList();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        Map<Integer, PveConf> confMap = ConfigManager.getInstance().getPveConfMap();

        for (PveConf conf : confMap.values()) {
            boolean finish = true;
            for (PveLevelConf lvlConf : conf.getLevelConfs()) {
                UserPveChapter chapter = UserPveChapterService.instance.findPveChapter(user.getId(), lvlConf.getGid());
                if (!chapter.isReward()) {
                    finish = false;
                }
            }
            if (finish && !ext.getPveChapters().contains(conf.getLevel())) {
                for (PveLevelConf lvlConf : conf.getLevelConfs()) {
                    if (lvlConf.getTotalRewards() != null && lvlConf.getTotalRewards().size() > 0) {
                        RewardService.getInstance().giveRewards(user, lvlConf.getTotalRewards());
                        ext.addChapterIndex(conf.getLevel());
                        AccountExtService.instance.update(ext);

                        r.addAll(lvlConf.getTotalRewards());
                    }
                }
            }
        }

        RPCRewardPve.Response resp = new RPCRewardPve.Response();
        resp.rewards = RewardUtil.combine(r);
        resp.pve = UserPveChapterService.instance.findCurrentPveChapters(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCFinishPveTip.Response finishPveTip(RequestContext context, RPCFinishPveTip.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        ext.setPveTip(true);
        AccountExtService.instance.update(ext);

        CommonResponse.getUpdate(user.getId()).pve = UserPveChapterService.instance.findCurrentPveChapters(user.getId());

        RPCFinishPveTip.Response resp = new RPCFinishPveTip.Response();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetMarchDistance.Response getMarchDistance(RequestContext context, RPCGetMarchDistance.Request request) {
        Assertion.isTrue(WorldMapManager.instance.isValidPos(request.toX, request.toY), "input pos error!");
        UserInfo user = context.getUser();
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(MapNode.toId(request.toX, request.toY));
        
        if (request.marchType == MarchType.transport.id()) {
            MapNodeManager.getInstance().lockNodes(fromNode.getId(), targetNode.getId());
        }

        Int2 from = new Int2(-1, -1);
        Int2 target = new Int2(-1, -1);

        List<Int2> path = new ArrayList<Int2>();
        double[] distance = new double[2];

        TroopService.instance.computePath(fromNode, targetNode, false, null, from, target, path, distance, ViceCityWarService.instance.isBlackLand());

        RPCGetMarchDistance.Response resp = new RPCGetMarchDistance.Response();
        if (path == null || path.size() < 2) {
            resp.distance = -1;
            resp.blackDistance = -1;
        } else {
            double totalDistance = distance[0];
            double blackDistance = distance[1];
            resp.distance = totalDistance - blackDistance;
            resp.blackDistance = blackDistance;
        }
        MarchType marchType = IdEnum.get(MarchType.class, request.marchType);
        if (marchType == MarchType.transport) {
            // 返回剩余支援次数 目标玩家剩余被支援次数    需要类型
            UserInfo userInfo = context.getUser();
            int remaining = TroopService.instance.transportTimesRemaining(userInfo, false);
            resp.assistanceCountRemaining = remaining;
            UserInfo targetUserInfo = AccountService.instance.getUserInfo(targetNode.getUserId());
            int targetRemaining = TroopService.instance.transportTimesRemaining(targetUserInfo, true);
            resp.assistanceTargetCountRemaining = targetRemaining;
            //LoggerService.debug("ASSIST query. user {} times {}, target user {} times {}", userInfo.getId(), remaining, targetUserInfo.getId(), targetRemaining);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCFindAllianceMovePos.Response findAllianceMovePos(RequestContext context, RPCFindAllianceMovePos.Request request) {
        UserInfo user = context.getUser();
        long posId = WorldMapManager.instance.findAllianceMovePos(user);
        RPCFindAllianceMovePos.Response r = new RPCFindAllianceMovePos.Response();
        r.x = MapNode.idToX(posId);
        r.y = MapNode.idToY(posId);
        return r;
    }

    @RPCMethodAnnotation
    public void automaticKillMonster(RequestContext context, RPCAutomaticKillMonster.Request request) {
        UserInfo user = context.getUser();

        WeekCardInfo info = WeekCardService.instance.getAutoKMWeekCard(user.getId());
        Assertion.notNull(info != null && info.getEndTime() > Time.nowLong(), RPCErrorType.ErrorDataError, "user %d info is null", user.getId());
        Assertion.notNull(request.maxlevel > request.minLevel, RPCErrorType.ErrorDataError, "user %d info is null", user.getId());
        AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
        
        if (akm == null) {
            akm = new AutomaticKillMonster();
            akm.setUserId(user.getId());
            akm.fillDate(request);
            AutomaticKMService.instance.create(akm);
            if (request.autoState != -1) {
                akm.setAutoState(request.autoState);
                AutomaticKMService.instance.fillAutomaticKillMonsterLog(user.getId(), new int[] {request.autoState, request.extState}, request.extLog);
            }
        } else {
            akm.fillDate(request);
            if (request.autoState != -1) {
                if (request.autoState == 0 && akm.getAutoState() == 1) {
                    akm.setAutoState(request.autoState);
                    AutomaticKMService.instance.fillAutomaticKillMonsterLog(user.getId(), new int[] {request.autoState, request.extState}, request.extLog);
                }
                if (request.autoState != 0) {
                    akm.setAutoState(request.autoState);
                    AutomaticKMService.instance.fillAutomaticKillMonsterLog(user.getId(), new int[] {request.autoState, request.extState}, request.extLog);
                }
            }
            AutomaticKMService.instance.update(akm);
        }
        CommonResponse.getUpdate(user.getId()).viewAutomaticKillMonster = akm.creatView();
    }

    @RPCMethodAnnotation
    public RPCAutomaticKillMonsterStartMarch.Response automaticKillMonsterStartMarch(RequestContext context, RPCAutomaticKillMonsterStartMarch.Request request) {     
        UserInfo user = context.getUser();
        WeekCardInfo info = WeekCardService.instance.getAutoKMWeekCard(user.getId());
        Assertion.isTrue(info != null && info.getEndTime() > Time.nowLong(), RPCErrorType.ErrorDataError, "user %d WeekCardInfo is null", user.getId());
        AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
        Assertion.isTrue(akm != null && akm.getAutoState() == 1, RPCErrorType.ErrorDataError, "user %d akm is null or autoState = 0", user.getId());
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(request.soldiers);
        Long fighterId = request.fighterId;
        if (fighterId != null) {
            Fighter fighter = FighterService.instance.getFighter(user.getId(), fighterId);
            if (fighter == null || !fighter.isIdle()) {
                fighterId = null;
            }
        }
        RPCAutomaticKillMonsterStartMarch.Response response = new RPCAutomaticKillMonsterStartMarch.Response();
        int timeLimit = akm.getTimeLimitInMinute();
        Map<Integer, List<Integer>> paramMap = GlobalConf.instance.getAutoPveParamMap();
        long nodeId = -1;
        if (timeLimit > 0 && paramMap.containsKey(timeLimit)) {
            int searchWidth = paramMap.get(timeLimit).get(0);
            int levelSearchCount = paramMap.get(timeLimit).get(1);
            float marchSpeed = TroopService.instance.computeMarchSpeed(user.getId(), soldiers, MarchType.npc, false);
            UserPveInfo pveInfo = NpcService.instance.getUserPveInfo(user);
            int curLevel = pveInfo.getMonsterLevel() + 1;
            if (curLevel >= akm.getMinLevel()) {
                nodeId = WorldMapManager.instance.findAutomaticKillMonsterNpc1(user, akm.getMinLevel(), Math.min(curLevel, akm.getMaxlevel()), searchWidth,
                        levelSearchCount, marchSpeed, timeLimit * Time.Minute);
            } else {
                LoggerService.error("user autoKillMonsterStartMarch config error!user={}, current pve level={}, akm min level={}", user.getId(), curLevel,
                        akm.getMinLevel());
            }
        } else {
            if (timeLimit > 0) {
                LoggerService.error("error automaticKillMonsterStartMarch timelimit parameter!timeLimit={}", timeLimit);
            }
            //如果限制时间参数不对，那么走原来的流程
            nodeId = searchNodeFromRange(user, akm.getMinLevel(), akm.getMaxlevel());
        }

        if (nodeId == -1) {
            if (!AutomaticKMService.instance.latestStateNoMonster(user.getId())) {// 最近一次的打怪日志不是"无怪可打"的话，则记录下日志
                AutomaticKMService.instance.fillAutomaticKillMonsterLog(user.getId(), AutomaticKillMonsterEnum.noMonster.id());
            }
            response.status = false;
            return response;
        }

        RPCStartMarch.Request startMarchRequest = new RPCStartMarch.Request();
        startMarchRequest.cate = MarchType.npc.id();
        startMarchRequest.toX = MapNode.idToX(nodeId);
        startMarchRequest.toY = MapNode.idToY(nodeId);
        startMarchRequest.soldiers = GameUtility.convertMapToIntList(soldiers);
        startMarchRequest.fighterId = fighterId;
        startMarchRequest.automaticKillMonsterIndex = request.automaticKillMonsterIndex;
        startMarch(context, startMarchRequest);
        response.status = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCAutomaticKillMonsterLog.Response automaticKillMonsterLog(RequestContext context, RPCAutomaticKillMonsterLog.Request request) {
        UserInfo user = context.getUser();

        RPCAutomaticKillMonsterLog.Response response = new RPCAutomaticKillMonsterLog.Response();
        AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
        if (akm == null) {
            return response;
        }
        int type = request.type;
        if (type == 1) {
            akm.setClickCount(akm.getClickCount() + 1);
            AutomaticKMService.instance.update(akm);
        } else if (type == 2) {
            List<Reward> usedItems = RewardUtil.fromList(akm.getUsedItems());
            List<Reward> addItems = RewardUtil.fromList(request.items);
            usedItems = RewardUtil.combine(usedItems, addItems);
            akm.setUsedItems(RewardUtil.toList(usedItems));
            AutomaticKMService.instance.update(akm);

            AutomaticKMService.instance.fillAutomaticKillMonsterLog(user.getId(), AutomaticKillMonsterEnum.usedItem.id(), request.items.get(1));

        } else if (type == 3) {
            List<AutomaticKillMonsterLog> logs = AutomaticKMService.instance.getAutomaticKillMonsterLog(user.getId(), 100);

            List<ViewAutomaticKMLog> list = Lists.newArrayList();
            for (AutomaticKillMonsterLog log : logs) {
                ViewAutomaticKMLog vlog = log.creatView();
                list.add(vlog);
            }
            response.list = list;
        }

        return response;
    }
    
    private long searchNodeFromRange(UserInfo user, int minLevel, int maxLevel) {
        long nodeId = -1;
        Set<Long> marchNodes = Sets.newHashSet();
        List<Map> resultMap = GameStorageManager.getInstance().getDbTool().getList("select from_node, to_node from " + TroopInfo.EntryName + " where march_type=" + MarchType.npc.id(), null);
        for (Map resultItem : resultMap) {
            long fromNode = ((Number) resultItem.get("from_node")).longValue();
            long toNode = ((Number) resultItem.get("to_node")).longValue();
            marchNodes.add(fromNode);
            marchNodes.add(toNode);
        }
        UserPveInfo pveInfo = NpcService.instance.getUserPveInfo(user);
        int curLevel = pveInfo.getMonsterLevel() + 1;
        AtomicInteger visitNodeCount = new AtomicInteger(0);
        if (curLevel >= minLevel && curLevel <= maxLevel) {
            if (maxLevel >= 25) {
                nodeId = WorldMapManager.instance.findNpc1GT25(user, minLevel, curLevel, marchNodes, visitNodeCount);
            } else {
                MapNode mapNode = WorldMapManager.instance.findNearestNode(user.getCityNodeId(), GlobalType.mapNpc1, minLevel, curLevel, 1, visitNodeCount);
                if (mapNode != null) {
                    nodeId = mapNode.getId();
                }
            }
        }
        if (nodeId == -1) {
            int openMonsterLevel = NpcService.instance.getMaxOpenMonsterLevel();
            for (int i = maxLevel; i >= minLevel; i--) {
                if (openMonsterLevel < i) {
                    break;
                }
                if (maxLevel >= 25) {
                    nodeId = WorldMapManager.instance.findNpc1GT25(user, minLevel, i, marchNodes, visitNodeCount);
                } else {
                    MapNode mapNode = WorldMapManager.instance.findNearestNode(user.getCityNodeId(), GlobalType.mapNpc1, i, i, 1, visitNodeCount);
                    if (mapNode != null) {
                        nodeId = mapNode.getId();
                    }
                }
                if (nodeId >= 0) {
                    break;
                }
            }
        }

        LoggerService.debug("findAutomaticKillMonsterNpc1 result! user={}, minLevel={}, maxLevel={}, visitNodeCount={}, node={}",
                user.getId(), minLevel, maxLevel, visitNodeCount.intValue(), nodeId);
        return nodeId;
    }
    
    private long createLess15LevelMonster(UserInfo user, int requestLevel, int typeId) {
        long nodeId = -1;
        int centerX = MapNode.idToX(user.getCityNodeId());
        int centerY = MapNode.idToY(user.getCityNodeId());
        List<Long> emptyIds = Lists.newArrayList();
        for (int loopIdx = 5; loopIdx <= 10; loopIdx++) {
            for (int x = centerX - loopIdx; x < centerX + loopIdx; x += 1) {
                for (int y = centerY - loopIdx; y < centerY + loopIdx; y += 1) {
                    if (x < 0 || x > WorldMapManager.instance.getMapWidth()) {
                        continue;
                    }
                    if (y < 0 || y > WorldMapManager.instance.getMapWidth()) {
                        continue;
                    }
                    long tempId = MapNode.toId(x, y);
                    Rect rect = WorldMapManager.instance.getRectInt(typeId, 0, tempId);
                    if (WorldMapManager.instance.isClearRect(rect) && !rect.isIntersect(WorldMapManager.instance.getBlacklandRect())) {
                        emptyIds.add(tempId);
                    }
                }
            }
        }
        if (!emptyIds.isEmpty()) {
            Collections.shuffle(emptyIds);
            NpcNodeInfo nodeInfo = WorldMapRegion.createNpc1Node(emptyIds.get(0), typeId, requestLevel, false);
            if (nodeInfo != null) {
                nodeId = nodeInfo.getNodeId();
                // 主动同步大地图数据
                CrossOptimizeManager.sendSyncMapDataMapNodeMessage(Lists.newArrayList(user.getId()), MapNodeManager.getInstance().getMapNodeRead(nodeId), true);
            }
        }
        return nodeId;
    }

    @RPCMethodAnnotation
    public RPCGetMiniMapData.Response getMiniMapData(RequestContext context, RPCGetMiniMapData.Request request) {
        if (request.serverId != null && request.serverId != ConstantConfig.server_id) {
            request.fromServerId = null;
            UserInfo user = context.getUser();
            request.reqUserId = user.getId();
            Assertion.isTrue(request.serverId <= 10000, RPCErrorType.ErrorAllianceBattleServerMaintain, "sync legend, allivs, survial, expedition map error");
            RPCGetMiniMapData.Response response = GSService.instance.tryForwardRequest(request.serverId, request, RPCGetMiniMapData.Response.class);
            return response;
        } else {
            UserInfo user = context.getUser();
            Long userId = user != null ? user.getId() : request.reqUserId;
            Assertion.notNull(userId, RPCErrorType.ErrorDataError, "request userId null");
            if (lastSyncMiniMapTimeMap.containsKey(userId)) {
                Assertion.isTrue(Time.nowLong() - lastSyncMiniMapTimeMap.get(userId) >= Time.Second * 10,
                        RPCErrorType.ErrorFrequentOperation, "user %d getMiniMapData too frequency", userId);
            }
            lastSyncMiniMapTimeMap.put(userId, Time.nowLong());
            RPCGetMiniMapData.Response response = new RPCGetMiniMapData.Response();
            response.superMinePos = new ArrayList<>();
            response.buffBuildingPos = new ArrayList<>();
            response.honorBuildingPos = new ArrayList<>();
            response.highEnergeOreMinePos = new ArrayList<>();
            response.mapNpc4Pos = new ArrayList<>();
            MapNodeManager.getInstance().fillNodePos(response.superMinePos, response.buffBuildingPos, response.honorBuildingPos, response.highEnergeOreMinePos, response.mapNpc4Pos);
            return response;
        }

    }

    @RPCMethodAnnotation
    public RPCGetAllianceMiniMapData.Response getAllianceMiniMapData(RequestContext context, RPCGetAllianceMiniMapData.Request request) {
        RPCGetAllianceMiniMapData.Response response = new RPCGetAllianceMiniMapData.Response();
        /*
        TreeMap<Integer, List<Integer>> superResourceMap = MapNodeManager.getInstance().getSuperResourceNodePosMap();
        response.superMines = new ArrayList<>();
        for (Entry<Integer, List<Integer>> entry : superResourceMap.entrySet()) {
            ViewMapBuildingPos superMinePos = new ViewMapBuildingPos();
            superMinePos.gid = entry.getKey();
            superMinePos.posList = entry.getValue();
            response.superMines.add(superMinePos);
        }
        */
        UserInfo user = context.getUser();
        if (user.isJumpedCrossWar()) {
            response.selfPos = (int) user.getJumpedCityNodeId();
            response.serverId = user.getJumpedServerId();
        } else {
            response.selfPos = (int) user.getCityNodeId();
            response.serverId = user.getFromServerId();
        }
        if (user.hasAlliance()) {
            response.allyPos = new ArrayList<>();
            if (user.isJumpedCrossWar()) {
                for (AllianceMember member : AllianceService.instance.getAllianceMembers(user.getAllianceId())) {
                    if (member.getRank() == ConstantConfig.alliance_member_rank5) {
                        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                        if (worldUser != null && worldUser.isJumpedCrossWar()) {
                            response.allianceChiefPos = (int) worldUser.getJumpedCityNodeId();
                        } else {
                            response.allianceChiefPos = -1;
                        }
                    }
                    if (member.getUserId() != user.getId()) {
                        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                        if (worldUser != null && worldUser.isJumpedCrossWar()) {
                            response.allyPos.add((int) worldUser.getJumpedCityNodeId());
                        }
                    }
                }
            } else {
                for (AllianceMember member : AllianceService.instance.getAllianceMembers(user.getAllianceId())) {
                    if (member.getRank() == ConstantConfig.alliance_member_rank5) {
                        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                        if (worldUser != null && !worldUser.isJumpedCrossWar()) {
                            response.allianceChiefPos = (int) worldUser.getCityNodeId();
                        } else {
                            response.allianceChiefPos = -1;
                        }
                    }
                    if (member.getUserId() != user.getId()) {
                        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                        if (worldUser != null && !worldUser.isJumpedCrossWar()) {
                            response.allyPos.add((int) worldUser.getCityNodeId());
                        }
                    }
                }
                if (!user.isJumpedCrossWar()) {
                    List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(user.getAllianceId());
                    for (AllianceBuildingInfo b : buildings) {
                        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(b.getGid())) {
                            if (!b.isDemolished() && b.getNodeId() != -1) {
                                boolean inTerritory = TerritoryManager.instance.isMapNodeInTerritory(b.getNodeId(), user.getAllianceId());
                                response.addAllianceBuildingPos(b.getGid(), (int) b.getNodeId(), inTerritory);
                            }
                        } else {
                            if (!b.isDemolished()) {
                                boolean inTerritory = TerritoryManager.instance.isMapNodeInTerritory(b.getNodeId(), user.getAllianceId());
                                response.addAllianceBuildingPos(b.getGid(), (int) b.getNodeId(), inTerritory);
                            } 
                        }
                        
                    }
                }
            }
            
        }
        
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
    	if(war != null && war.isFight()) {
    		List<ViewMapBuildingPos> carnivalBuildingPos = new ArrayList<>();
    		List<SuperCarnivalWarRobAlli> robAlliances = SuperCarnivalDbToolManager.instance.findAllWarRobAllisByWarId(war.getId());
    		for(SuperCarnivalWarRobAlli robAlli : robAlliances) {
    			AllianceCarnivalBuilding carnivalBuilding = AllianceBuildingService.instance.getAllianceCarnivalBuilding(robAlli.getAllianceId());
    			if(carnivalBuilding == null || carnivalBuilding.isDemolished())
    				continue;
				if(user.isJumpedCrossWar() ) {
					if(robAlli.getServerId() == user.getJumpedServerId() && carnivalBuilding != null) {
						MapNodeManager.getInstance().addNodePos(carnivalBuildingPos, carnivalBuilding.getGid(), carnivalBuilding.getLevel(), carnivalBuilding.getNodeId());
					}
				}else {
					if(robAlli.getServerId() == ConstantConfig.server_id && carnivalBuilding != null) {
						MapNodeManager.getInstance().addNodePos(carnivalBuildingPos, carnivalBuilding.getGid(), carnivalBuilding.getLevel(), carnivalBuilding.getNodeId());
					}
				}
    		}
    		response.carnivalBuildingPos = carnivalBuildingPos;
    	}
        
        return response;
    }
    
    @RPCMethodAnnotation
    public void finishMiniMapGuide(RequestContext context, RPCFinishMiniMapGuide.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        userInfoExt.setMiniMapGuide(true);
        AccountExtService.instance.update(userInfoExt);
        CommonResponse.getUpdate(user.getId()).miniMapGuide = userInfoExt.getMiniMapGuide();
    }
    
    @RPCMethodAnnotation
    public RPCSyncMapCarnivalBuilding.Response syncMapCarnivalBuilding(RequestContext context, RPCSyncMapCarnivalBuilding.Request request) {
        if (request.serverId != null && request.serverId != ConstantConfig.server_id) {
            request.fromServerId = null;
            Assertion.isTrue(request.serverId <= 10000, RPCErrorType.ErrorAllianceBattleServerMaintain, "sync legend, allivs, survial, expedition map error");
            RPCSyncMapCarnivalBuilding.Response msg = GSService.instance.tryForwardRequest(request.serverId, request, RPCSyncMapCarnivalBuilding.Response.class);
            return msg;
        } else {
        	RPCSyncMapCarnivalBuilding.Response msg = new RPCSyncMapCarnivalBuilding.Response();
            long nodeId = request.nodeId;

            MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if(node instanceof AllianceCarnivalCityNode) {
            	ViewMapNode viewNode = ViewService.instance.createMapNodeView(0, node);
            	msg.buildingData = viewNode;
            }
            
            return msg;
        }

    }
}
