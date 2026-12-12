package com.camelgames.doomsdayserver.world;

import com.alibaba.fastjson.JSON;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceBossNpcState;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.DestroyIosState;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.ActivityMonsterState;
import com.camelgames.doomsdayserver.bean.ActivityNpcNodeInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossGlobalState;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.ArtifactBossNodeInfo;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.HighEnergeOreNodeInfo;
import com.camelgames.doomsdayserver.bean.Npc6NodeInfo;
import com.camelgames.doomsdayserver.bean.PveChapterNodeInfo;
import com.camelgames.doomsdayserver.bean.SummonMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.TreasureNodeInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.VisitNpcNodeInfo;
import com.camelgames.doomsdayserver.bean.WaterMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.activity.common.Npc6ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.VisitNpcActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WaterMonsterActivityConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.schedule.AllianceBossWaveBossCreateEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceBossBuildingBurnEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceBuildingBurnEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceBuildingEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceHonourBuildingEvent;
import com.camelgames.doomsdayserver.schedule.FinishBuildingEvent;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.FinishNoviceProtectEvent;
import com.camelgames.doomsdayserver.schedule.FinishRecoverSuperResourceEvent;
import com.camelgames.doomsdayserver.schedule.FinishWallBurnEvent;
import com.camelgames.doomsdayserver.schedule.FinishZombiePetExploreEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.StartRallyMarchEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgODManager;
import com.camelgames.doomsdayserver.service.ServerShieldLogService;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.WorshipService;
import com.camelgames.doomsdayserver.service.activity.ActivityMonsterManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.Npc6ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.VisitNpcActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WaterMonsterActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.path.BigMapManager;
import com.camelgames.doomsdayserver.world.InvalidCityNodeManager.Status;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class WorldLoader {
    JdbcDBTool dbTool;
    WorldEntityManager entityManager;
    static WorldLoader instance;

    public WorldLoader() {
        this.entityManager = WorldEntityManager.instance;
        this.dbTool = GameStorageManager.getInstance().getDbTool();
    }

    public static WorldLoader getInstance() {
        if (instance == null) {
            instance = new WorldLoader();
        }
        return instance;
    }

    public void load() {
        long time = Time.nowLong();
        MapNodeManager.getInstance().load();

        //大地图寻路的数据依赖于区域数据获取，所以需要在MapNodeManager load以后
        BigMapManager.instance.onBootstrap();

        mergeServerRelocateCityNode();
        LoggerService.debug("loading merge server relocate citynode completed, used " + (Time.nowLong() - time) + " ms.");
        LoggerService.info("loading static map completed, used " + (Time.nowLong() - time) + " ms.");
        loadMapNodes();
        time = Time.nowLong();
        LoggerService.info("loading alliance completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        loadWorldAllianceBoss();
        LoggerService.info("loading world alliance boss completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        loadTroops();
        LoggerService.info("loading troops completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        //        loadCrossTroops();
        //        LoggerService.debug("loading cross troops completed, used " + (Time.nowLong() - time) + " ms.");
        //        time = Time.nowLong();
        //        loadSpaceWarTroops();
        //        LoggerService.debug("loading spacewar troops completed, used " + (Time.nowLong() - time) + " ms.");
        //        time = Time.nowLong();
        loadUserBuildingEvents();
        LoggerService.info("loading user building events completed, used " + (Time.nowLong() - time) + " ms.");
        
        loadUserPetExploreEvents();
    }

    private void mergeServerRelocateCityNode() {
        List<Long> relocateUsers = dbTool.getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where city_node=-1", Long.class);
        if (relocateUsers.size() > 0) {
            List<Long> emptyNodeIds = Lists.newArrayList();
            for (int x = 4; x <= WorldMapManager.instance.getMapHeight() - 4; x += 2) {
                for (int y = 4; y <= WorldMapManager.instance.getMapWidth() - 4; y += 2) {
                    long nodeId = MapNode.toId(x, y);
                    if (WorldMapManager.instance.isCityRectInBlacklanRect(nodeId))
                        continue;
                    emptyNodeIds.add(nodeId);
                }
            }
            Collections.shuffle(emptyNodeIds);

            Map<Long, Long> relocateMap = Maps.newHashMap();
            for (int idx = 0; idx < relocateUsers.size(); idx++) {
                long nodeId = 0;
                if (emptyNodeIds.size() > 0) {
                    nodeId = emptyNodeIds.remove(0);
                }
                relocateMap.put(relocateUsers.get(idx), nodeId);
            }
            LoggerService.debug("merge server first started to relocate city ndoe:" + JSON.toJSONString(relocateMap));
            for (Entry<Long, Long> ent : relocateMap.entrySet()) {
                dbTool.executeUpdate("update " + UserInfo.EntryTableName + " set city_node=" + ent.getValue() + " where id=" + ent.getKey(), new Object[] {});
            }
        }
    }

    private void loadWorldAllianceBoss() {
        List<AllianceBossGlobalState> globalStateList = dbTool.queryList("select * from " + AllianceBossGlobalState.EntryTableName + " order by id desc limit 1", AllianceBossGlobalState.class,
                new Object[0]);
        AllianceBossGlobalState newestState = null;
        for (AllianceBossGlobalState st : globalStateList) {
            if (newestState == null) {
                newestState = st;
            }
        }
        if (newestState != null && newestState.isViewTime()) {
            // 创建所有的联盟boss事件
            List<AllianceBossState> allianceBossStateList = dbTool.queryList("select * from " + AllianceBossState.EntryTableName + " where global_state_id = ?", AllianceBossState.class, new Object[] {
                    newestState.getId() });

            long now = Time.nowLong();
            for (AllianceBossState st : allianceBossStateList) {
                long delay = st.getNextWaveTime() - now;
                ScheduleEventManager.instance.submit(new AllianceBossWaveBossCreateEvent(delay, st.getAllianceId()));
            }

            // 找到所有有效的npc
            List<AllianceBossNpcInfo> npcList = dbTool.queryList("select * from " + AllianceBossNpcInfo.EntryTableName + " where global_state_id=? and state = ?", AllianceBossNpcInfo.class,
                    new Object[] { newestState.getId(), AllianceBossNpcState.alive.id() });
            for (AllianceBossNpcInfo npcInfo : npcList) {
                WorldAllianceBossNpc worldNpc = new WorldAllianceBossNpc(npcInfo);
                worldNpc.create();
            }
        }

        // alianceBossTroop
        List<Map> resultMap = dbTool.getList(
                "select a.user_id, a.id*10000+a.server_id as id from troop_info a where user_id= -2 and alliance_boss_id>0 order by end_march_time", null);
        for (Map resultItem : resultMap) {
            long id = (Long) resultItem.get("id");
            long userId = (Long) resultItem.get("user_id");
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, id);
            if (troopInfo != null) {
                recoverTroop(troopInfo);
            }
        }

    }

    private void loadMapNodes() {
        KingdomWarService.instance.createKingdomWarNodes();
        ViceCityWarService.instance.createViceCityWarNodes();
        WorshipService.instance.createAlliAltarNodes();
        
        long time = Time.nowLong();
        loadAllianceCarnivalCityNodes();
        LoggerService.info("loading alliance carnival node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadResourceNodes();
        LoggerService.info("loading resource node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadBuffBuildingNodes();
        LoggerService.info("loading buffBuilding node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadNpcNodes();
        LoggerService.info("loading npc node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadAllianceBuildingNodes();
        LoggerService.info("loading alliance building node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadLocalCityNodes();
        LoggerService.info("loading city node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadCrossWarCityNodes();
        LoggerService.info("loading cursade city node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadSpaceWarCityNodes();
        LoggerService.info("loading spacewar city node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadActNpcNodes();
        LoggerService.info("loading activityNpc node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadHalloweenNpcNodes();
        LoggerService.info("loading halloweenNpc node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadWaterMonsterNodes();
        LoggerService.info("loading water monster node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadSummonMonsterNodes();
        LoggerService.info("loading summon monster node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadTreasureNodes();
        LoggerService.info("loading treasure node completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        loadNpc6Nodes();
        LoggerService.info("loading npc6 node completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        loadPveChapterNodes();
        LoggerService.info("loading pve chapter node completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        loadHighEnergeOreNodes();
        LoggerService.info("loading high energe ore node completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        loadArtifactBossNodes();
        LoggerService.info("loading artifact boss node completed, used " + (Time.nowLong() - time) + " ms.");

    }

    private void loadCrossWarCityNodes() {
        //        CrossKingdomWar currentWar = CrossKingdomWarService.instance.getCurrentWar();
        //        if (currentWar != null && currentWar.getDefendServerId() == ConstantConfig.server_id && currentWar.inMoveCityStage()) {
        //            JdbcDBTool crossDBTool = GameStorageManager.getInstance().getDbToolByServerId(currentWar.getAttackServerId());
        //            loadCityNodes(false, crossDBTool);
        //        }
    }

    private void loadSpaceWarCityNodes() {
        //        SpaceWar currentWar = SpaceWarService.instance.getCurrentWar();
        //        if (currentWar != null && currentWar.getBattleServerList().contains(ConstantConfig.server_id)) {
        //            JdbcDBTool crossDBTool = GameStorageManager.getInstance().getDbToolByServerId(currentWar.getOtherSvr());
        //            loadCityNodes(false, crossDBTool);
        //        }
    }

    private void loadHalloweenNpcNodes() {
        VisitNpcActivityConf conf = VisitNpcActivityManager.instance.getCurrentActivity();
        if (conf != null && conf.isStarted() && !conf.isFinished()) {
            List<VisitNpcNodeInfo> nodes = dbTool.findAll(VisitNpcNodeInfo.class);
            for (VisitNpcNodeInfo node : nodes) {
                try {
                    MapNodeManager.getInstance().createHalloweenNode(node.getNodeId(), node.getGid(), node.getLevel(), node.getId(), node.getActivityId());
                } catch (RPCError rpcError) {
                    if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                        LoggerService.debug("load halloweenNpc node {} failed, ignore it", node.getNodeId());
                    } else {
                        throw rpcError;
                    }
                }
            }
        }
    }

    private void loadActNpcNodes() {
        if (ActivityMonsterManager.instance.hasValidAct()) {
            ActivityMonsterState bossState = ActivityService.instance.getCurrentActivityBossState();
            // 如果怪物没有完成初始化,那么删除血量小于1的怪物
            boolean completeInitialMonster = false;
            if (bossState != null) {
                completeInitialMonster = bossState.isCompleteInitialMonster();
            }

            List<Map> resultMap = dbTool.getList("select id, node_id, level, gid,hp,fight_count from " + ActivityNpcNodeInfo.EntryTableName, null);
            boolean oldValue = ConstantConfig.relocate_overlap;
            ConstantConfig.relocate_overlap = false;
            for (Map resultItem : resultMap) {
                try {
                    // 这种情况出现在,第二次活动上线后第一个1分钟 服务器重启,活动野怪没有被初始化
                    if (!completeInitialMonster) {
                        double hp = ((Number) resultItem.get("hp")).doubleValue();
                        if (hp != 1) {
                            continue;
                        }
                    }
                    loadActivityNpcNode(resultItem);
                } catch (RPCError rpcError) {
                    if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                        LoggerService.debug("load activityNpc node {} failed, ignore it", JsonUtils.toString(resultItem));
                        long id = ((Number) resultItem.get("id")).longValue();
                        dbTool.getJdbcTemplate().execute("delete from " + ActivityNpcNodeInfo.EntryTableName + " where id = " + id);
                    } else {
                        throw rpcError;
                    }
                }
            }
            ConstantConfig.relocate_overlap = oldValue;
        } else {
            int count = dbTool.executeUpdate("delete from " + ActivityNpcNodeInfo.EntryTableName, null);
            LoggerService.debug("load and remove activityNpc Node {} ", count);

        }
    }

    public void loadActivityNpcNode(Map resultItem) {
        long id = ((Number) resultItem.get("id")).longValue();
        long nodeId = ((Number) resultItem.get("node_id")).longValue();
        int level = ((Number) resultItem.get("level")).intValue();
        int gid = ((Number) resultItem.get("gid")).intValue();
        double hp = ((Number) resultItem.get("hp")).doubleValue();
        MapNodeManager.getInstance().createActivityNpcNode(nodeId, gid, level, id, hp);

    }

    private void loadNpcNodes() {
        List<Map> resultMap = dbTool.getList("select id, node_id, level, gid from npc_node", null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                loadNpcNode(resultItem);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load npc node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from npc_node where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    private void loadNpcNode(Map resultItem) {
        long id = ((Number) resultItem.get("id")).longValue();
        long nodeId = ((Number) resultItem.get("node_id")).longValue();
        int level = ((Number) resultItem.get("level")).intValue();
        int gid = ((Number) resultItem.get("gid")).intValue();
        MapNodeManager.getInstance().createNpcNode(nodeId, gid, level, id);
        // NpcNode node = MapNodeManager.getInstance().createNpcNode(nodeId,
        // gid,
        // level, id);
        // if (node.getId() != nodeId) {
        // NpcNodeInfo npcNodeInfo =
        // NpcService.instance.getStorageManager().get(NpcNodeInfo.class, id);
        // npcNodeInfo.setNodeId(node.getId());
        // NpcService.instance.update(npcNodeInfo);
        // LoggerService.debug("relocate npc node {}, from {} to {}", id,
        // nodeId, node.getId());
        // }
    }

    private void loadUserBuildingEvents() {
        List<Map> resultMap = dbTool.getList("select id, user_id, finish_time, status from user_building where id>0 and status in (?,?,?,?)", new Object[] { BuildingStatus.producing.id(),
                BuildingStatus.construct.id(), BuildingStatus.upgrading.id(), BuildingStatus.demolishing.id() });
        for (Map resultItem : resultMap) {
            long id = ((Number) resultItem.get("id")).longValue();
            long userId = ((Number) resultItem.get("user_id")).longValue();
            int finishTime = ((Number) resultItem.get("finish_time")).intValue();
            BuildingStatus status = IdEnum.get(BuildingStatus.class, (Integer) resultItem.get("status"));
            ScheduleEvent event = new FinishBuildingEvent(userId, id, finishTime, status);
            ScheduleEventManager.instance.submit(event);
        }
    }

    private void loadAllianceBuildingNodes() {
        long time = Time.nowLong();
        List<Map> resultMap = dbTool.getList(
                "select id, alliance_id, gid, level, finish_burn_time, burning, start_burn_time, start_recover_time, hp, node_id, rebuild_cd,in_alliance_boss, demolished, expired_time from alliance_building",
                new Object[] {});
        LoggerService.info("loadAllianceBuildingNodes sql completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        List<Map> retryList = new ArrayList<Map>();
        List<Long> alliancePortalGateIds = new ArrayList<Long>();
        List<Long> allianceIds = new ArrayList<Long>();
        Map<Long, Long> allianceHieronIds = Maps.newHashMap();
        Map<Long, Long> allianceCityIds = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            try {
                loadAllianceBuildingNode(resultItem);
                long id = ((Number) resultItem.get("id")).longValue();
                int gid = ((Number) resultItem.get("gid")).intValue();
                long allianceId = ((Number) resultItem.get("alliance_id")).intValue();
                boolean demolished = ((Number)resultItem.get("demolished")).intValue() == 1;
                if (gid == GlobalType.mapAlliancePortalGate.id()) {
                    alliancePortalGateIds.add(id);
                    allianceIds.add(allianceId);
                } else if (gid == GlobalType.mapAllianceHieron.id() && !demolished) {
                    allianceHieronIds.put(allianceId, id);
                } else if (gid == GlobalType.mapAllianceCity.id() && !demolished) {
                    allianceCityIds.put(allianceId, id);
                }
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    retryList.add(resultItem);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = true;
        for (Map resultItem : retryList) {
            loadAllianceBuildingNode(resultItem);
        }
        LoggerService.info("loadAllianceBuildingNodes alliance building node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        for (Entry<Long, Long> hieronIds : allianceHieronIds.entrySet()) {
            if (!allianceCityIds.containsKey(hieronIds.getKey())) {
                // 该联盟有科研所，没有主城
                AllianceBuildingInfo hieron = AllianceBuildingService.instance.getAllianceBuilding(hieronIds.getKey(), hieronIds.getValue());
                if (hieron != null) {
                    AllianceBuildingService.instance.destory(hieron, true);
                    LoggerService.info("destroy alliance {} building. id {} gid {}.", hieron.getAllianceId(), hieron.getId(), hieron.getGid());
                } else {
                    LoggerService.info("alliance {} AllianceBuildingInfo is null, id {}.", hieronIds.getKey(), hieronIds.getValue());
                }
            }
        }
        LoggerService.info("loadAllianceBuildingNodes remove invalid AllianceHieron, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        for (int i = 0; i < alliancePortalGateIds.size(); i++) {
            long portalGateId = alliancePortalGateIds.get(i);
            long allianceId = allianceIds.get(i);
            AllianceBuildingInfo portalGate = AllianceBuildingService.instance.getAllianceBuilding(allianceId, portalGateId);
            if (!portalGate.isConstructing()) {
                AllianceBuildingInfo portalTower = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAlliancePortalTower);
                if (portalTower != null && !portalTower.isDemolished()) {
                    AlliancePortalManager.instance.createPortalLine(portalTower.getAllianceId(), portalTower.getNodeId(), portalGate.getNodeId());
                }
            }
        }
        LoggerService.info("loadAllianceBuildingNodes portal line completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        resultMap = dbTool.getList("select id from alliance", new Object[] {});
        for (Map resultItem : resultMap) {
            long allianceId = ((Number) resultItem.get("id")).longValue();
            TerritoryManager.instance.refreshTerritory(allianceId);
            TerritoryManager.instance.refreshInactiveTerritory(allianceId);
            RankingManager.instance.recordRanking(RankInfoType.AllianceTerritory, allianceId);
        }
        LoggerService.info("loadAllianceBuildingNodes refresh territory completed, used " + (Time.nowLong() - time) + " ms.");
        ConstantConfig.relocate_overlap = oldValue;
    }

    private void loadAllianceBuildingNode(Map resultItem) {
        long id = ((Number) resultItem.get("id")).longValue();
        long allianceId = ((Number) resultItem.get("alliance_id")).longValue();
        long globalStateId = ((Number) resultItem.get("in_alliance_boss")).longValue();
        int gid = ((Number) resultItem.get("gid")).intValue();
        int level = ((Number) resultItem.get("level")).intValue();
        int finishTime = ((Number) resultItem.get("finish_burn_time")).intValue();
        boolean burning = ((Number) resultItem.get("burning")).intValue() == 1;
        long nodeId = ((Number) resultItem.get("node_id")).longValue();
        int startBurnTime = ((Number) resultItem.get("start_burn_time")).intValue();
        int startRecoverTime = ((Number) resultItem.get("start_recover_time")).intValue();
        int rebuildCd = ((Number) resultItem.get("rebuild_cd")).intValue();
        int hp = ((Number) resultItem.get("hp")).intValue();
        boolean demolished = ((Number) resultItem.get("demolished")).intValue() == 1;
        int expiredTime = ((Number) resultItem.get("expired_time")).intValue();
        if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
            if (AllianceBuildingConfManager.getInstance().isHonourBuilding(gid)) {
                ScheduleEventManager.instance.submit(new FinishAllianceHonourBuildingEvent(allianceId, id, expiredTime));
            }
            if (demolished || nodeId == -1) {
                return;
            }
        } else {
            if (demolished) {
                return;
            }
        }
        AllianceMapNode buildingNode = MapNodeManager.getInstance().createAllianceMapNode(nodeId, allianceId, id, gid, finishTime, startBurnTime,
                startRecoverTime, hp, rebuildCd, globalStateId, level);
        if (buildingNode.getId() != nodeId) {
            AllianceBuildingInfo buildingInfo = AllianceBuildingService.instance.getAllianceBuilding(allianceId, id);
            buildingInfo.setNodeId(buildingNode.getId());
            AllianceBuildingService.instance.update(buildingInfo);
            LoggerService.debug("relocate alliance node {}, from {} to {}", id, nodeId, buildingNode.getId());
        }

        buildingNode.setBurning(burning);
        if (buildingNode.getType() == GlobalType.mapAlliancePortalGate && rebuildCd > 0) {
            ScheduleEventManager.instance.submit(new FinishAllianceBuildingEvent(allianceId, id, rebuildCd));
        }
        if (buildingNode.isBurning()) {
            if (globalStateId > 0) {
                ScheduleEventManager.instance.submit(new FinishAllianceBossBuildingBurnEvent(allianceId, id, finishTime, globalStateId));
            } else {
                ScheduleEventManager.instance.submit(new FinishAllianceBuildingBurnEvent(allianceId, id, finishTime));
            }
        }
        
    }

    void loadResourceNodes() {
        List<Map> resultMap = dbTool.getList("select id,node_id, level, gid, recover_time,farmed_resource from resource_node", null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                loadResourceNode(resultItem);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load resource node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from resource_node where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }
    
    void loadBuffBuildingNodes() {
        List<Map> resultMap = dbTool.getList("select id, node_id, gid,level from buff_building_node", null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                loadBuffBuildingNode(resultItem);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load buffBuilding node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from buff_building_node where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    void loadHighEnergeOreNodes() {
        List<HighEnergeOreNodeInfo> nodes = dbTool.findAll(HighEnergeOreNodeInfo.class);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (HighEnergeOreNodeInfo nodeInfo : nodes) {
            try {
                MapNodeManager.getInstance().createHighEnergeOreNode(nodeInfo.getNodeId(), GlobalType.mapHighEnergeOreMine.id(), nodeInfo.getId());
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load high energe ore node {} failed, ignore it", nodeInfo.toString());
                    dbTool.getJdbcTemplate().execute("delete from " + new HighEnergeOreNodeInfo().getEntryTableName() + " where id = " + nodeInfo.getId());
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    void loadBuffBuildingNode(Map resultItem) {
        long id = ((Number) resultItem.get("id")).longValue();
        long nodeId = ((Number) resultItem.get("node_id")).longValue();
        int level = ((Number) resultItem.get("level")).intValue();
        int gid = ((Number) resultItem.get("gid")).intValue();
        MapNodeManager.getInstance().createBuffBuildingNode(nodeId, gid, level, id);
    }
    

    void loadResourceNode(Map resultItem) {
        long id = ((Number) resultItem.get("id")).longValue();
        long nodeId = ((Number) resultItem.get("node_id")).longValue();
        int level = ((Number) resultItem.get("level")).intValue();
        int gid = ((Number) resultItem.get("gid")).intValue();
        int recoverTime = ((Number) resultItem.get("recover_time")).intValue();
        ResourceNode node = MapNodeManager.getInstance().createResourceNode(nodeId, gid, level, id);

        boolean recovering = recoverTime != 0; // 己恢复的recovertime应该是0
        if (recovering) {
            node.startRecovering();
            node.update();
        }
        if (node.isRecovering()) {
            ScheduleEventManager.instance.submit(new FinishRecoverSuperResourceEvent(node.getId(), (int) ((recoverTime - Time.nowInt()) * Time.Second)));
        }

        // if (node.getId() != nodeId) {
        // ResourceNodeInfo resourceNodeInfo =
        // FarmService.instance.getStorageManager().get(ResourceNodeInfo.class,
        // id);
        // resourceNodeInfo.setNodeId(node.getId());
        // FarmService.instance.update(resourceNodeInfo);
        // LoggerService.debug("relocate resource node {}, from {} to {}", id,
        // nodeId, node.getId());
        // }
    }

    void loadCityNodes(boolean local, JdbcDBTool dbTool) {
        long time = 0;
        time = Time.nowLong();
        Set<Long> fogs = Sets.newHashSet();
        List<Map> resultMap = dbTool.getList("select user_id from " + CityBuff.EntryTableName + " where gid=" + GlobalType.itemFog.id() + " and expire_time>" + Time.nowLong(), new Object[] {});
        for (Map row : resultMap) {
            fogs.add(((Number) row.get("user_id")).longValue());
        }
        LoggerService.info("loadLocalCityNodes.fogs sql completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        Set<Long> shields = Sets.newHashSet();
        resultMap = dbTool.getList("select user_id from " + CityBuff.EntryTableName + " where gid=" + GlobalType.itemProtect.id() + " and expire_time>" + Time.nowLong(), new Object[] {});
        for (Map row : resultMap) {
            shields.add(((Number) row.get("user_id")).longValue());
        }
        LoggerService.info("loadLocalCityNodes.shields sql completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        resultMap = dbTool.getList("select user_id, finish_burn_time from wall_info where burning = 1", null);
        Map<Long, Integer> burning = Maps.newHashMap();
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            int finishTime = ((Number) row.get("finish_burn_time")).intValue();
            burning.put(userId, finishTime);
        }
        LoggerService.info("loadLocalCityNodes.wall_info burning sql completed, used " + (Time.nowLong() - time) + " ms.");

        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        List<Long> banIds = BanService.instance.getBanUserIdList();
        String idStr = StringUtils.join(banIds, ",");
        if (banIds.size() == 0) {
            idStr = "-1";
        }
        time = Time.nowLong();
        List<Map> retryList = new ArrayList<Map>();
        resultMap = dbTool.getList(
                "select a.id as user_id, a.city_node as city_node, b.level as city_level, a.jumped_crosswar as jumped_crosswar, a.jumped_server_id as jumped_server_id, a.jumped_city_node as jumped_city_node, a.last_sync_time as last_sync_time , a.alliance_id as alliance_id from user_info a, user_building b where a.id = b.user_id and b.gid=16842755 and a.id not in("
                        + idStr + ") and a.destroy_ios_state!=" + DestroyIosState.FinishDestroy.id()
                        + " and (b.level>? or a.last_sync_time > ? or a.create_time > ? or a.alliance_id>0) and (b.level>? or a.last_sync_time > ? or a.create_time > ? or a.alliance_id>0)"
                        + (local ? "" : " and a.jumped_crosswar = 1 and a.jumped_server_id = " + ConstantConfig.server_id) + " order by a.last_sync_time desc",
                new Object[] { 2, Time.nowInt() - 24 * 3600, Time.nowInt() - 24 * 3600, 1, Time.nowInt() - 4 * 3600, Time.nowInt() - 4 * 3600 });
        LoggerService.info("loadLocalCityNodes.city node sql completed, used " + (Time.nowLong() - time) + " ms.");
        long startupShieldDuraton = ServerShieldLogService.instance.getStartupShieldDuration();

        time = Time.nowLong();
        for (Map resultItem : resultMap) {
            try {
                loadCityNode(resultItem, fogs, shields, burning, startupShieldDuraton);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    retryList.add(resultItem);
                } else {
                    throw rpcError;
                }
            }
        }

        ConstantConfig.relocate_overlap = true;
        for (Map resultItem : retryList) {
            loadCityNode(resultItem, fogs, shields, burning, startupShieldDuraton);
        }
        LoggerService.info("loadLocalCityNodes.loadCityNode memory completed, used " + (Time.nowLong() - time) + " ms.");

        ConstantConfig.relocate_overlap = oldValue;
        LoggerService.debug("server started and load " + resultMap.size() + " user city!");
    }

    void loadLocalCityNodes() {
        this.loadCityNodes(true, dbTool);
        long time = 0;
        time = Time.nowLong();
        List<Map> resultMap = dbTool.getList("select monster_level from user_pve where monster_level>-1", null);
        for (Map row : resultMap) {
            int monsterLevel = ((Number) row.get("monster_level")).intValue();
            NpcService.instance.addMonsterLevel(monsterLevel);
        }
        LoggerService.info("loadLocalCityNodes.monster_level completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        long now = Time.nowLong();
        resultMap = dbTool.getList("select id,create_time from " + UserInfo.EntryTableName + " where novice_protect=1", new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("id")).longValue();
            int createTime = ((Number) row.get("create_time")).intValue();
            long delay = createTime * Time.Second + GlobalConf.instance.getNoviceProtectTime() - now;
            ScheduleEventManager.instance.submit(new FinishNoviceProtectEvent(userId, delay));
        }
        LoggerService.info("loadLocalCityNodes.novice_protect completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        List<CityBuff> buffs = dbTool.findAll(CityBuff.class);
        for (CityBuff buff : buffs) {
            if (!buff.isPermanentSkin()) {
                ScheduleEventManager.instance.submit(new FinishCityBuffEvent(buff.getUserId(), buff.getGid(), buff.getExpireTime()));
                CityBuffService.instance.startFinishProtectCityOfflineEvent(buff);
                OfflineMsgODManager.tryPushCreateBuffExpireMsg(buff.getUserId(), buff.getGid(), buff.getExpireTime());
            }
        }
        LoggerService.info("loadLocalCityNodes.citybuff completed, used " + (Time.nowLong() - time) + " ms.");
    }

    private void loadCityNode(Map resultItem, Set<Long> fogs, Set<Long> shields, Map<Long, Integer> burning, long startupShieldDuration) {
        long userId = ((Number) resultItem.get("user_id")).longValue();
        long cityNodeId = ((Number) resultItem.get("city_node")).longValue();
        int citylevel = ((Number) resultItem.get("city_level")).intValue();
        long crossCityNodeId = ((Number) resultItem.get("jumped_city_node")).longValue();
        int jumpedServerId = ((Number) resultItem.get("jumped_server_id")).intValue();
        int lastSyncTime = ((Number) resultItem.get("last_sync_time")).intValue();
        boolean jumpedCrosswar = ((Number) resultItem.get("jumped_crosswar")).intValue() == 1;
        long allianceId = ((Number)resultItem.get("alliance_id")).longValue();
        
        Status status = InvalidCityNodeManager.instance.getStatus(citylevel, allianceId, lastSyncTime);
        if (status == Status.Invalid) {
            return;
        } else if (status == Status.Pending) {
            InvalidCityNodeManager.instance.updateUserInfo(userId, citylevel, allianceId, lastSyncTime);
        }

        cityNodeId = (jumpedCrosswar && jumpedServerId == ConstantConfig.server_id) ? crossCityNodeId : cityNodeId;

        boolean fog = fogs.contains(userId);
        boolean shield = shields.contains(userId);
        if (startupShieldDuration > 0 && lastSyncTime > Time.nowInt() - 3 * Time.Day / 1000) {
            CityBuff shieldBuff = CityBuffService.instance.findBuff(userId, GlobalType.itemProtect);
            if (!shield || shieldBuff == null) {
                shieldBuff = CityBuffService.instance.createBuff(userId, GlobalType.itemProtect.id(), 0, Time.nowLong() + startupShieldDuration);
            } else {
                shieldBuff.setExpireTime(shieldBuff.getExpireTime() + startupShieldDuration);
                CityBuffService.instance.update(shieldBuff);
            }
            if (shieldBuff != null)
                ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));
            shield = true;
        }

        CityService.instance.addCityLevel(citylevel);
        CityNode mapNode = null;
//        Rect blacklandRect = WorldMapManager.instance.getBlacklandRect();
//        boolean isIntersectBlackland = MapBuildingConfManager.getInstance().getRect(GlobalType.mapCity.id(), cityNodeId).isIntersect(blacklandRect);
        boolean isIntersectBlackland = WorldMapManager.instance.isRectIntersectBlackLand(MapBuildingConfManager.getInstance().getRect(GlobalType.mapCity.id(), cityNodeId));
        if (citylevel < GlobalConf.instance.getBlacklandLimitLevel() && isIntersectBlackland) {
            long randomNodeId = WorldMapRegionManager.instance.getRandomScrollCityNodeId();
            UserInfo user = AccountService.instance.getUserInfo(userId);
            user.setCityNodeId(randomNodeId);
            AccountService.instance.update(user);
            LoggerService.error("worldloader relocate city node!low city in blackLand! user={}, oldNode={}, newNode={}", userId, cityNodeId, randomNodeId);
            WorldMapManager.instance.addMoveCityLog(userId, cityNodeId, randomNodeId, CityMoveType.Bootstrap, "BlackLand");
            return;
        } else {
            mapNode = (CityNode) MapNodeManager.getInstance().createCityNode(cityNodeId, userId, citylevel, fog, shield, true);
        }
        if (burning.containsKey(userId) && !jumpedCrosswar) {
            mapNode.setBurning(true);
            ScheduleEventManager.instance.submit(new FinishWallBurnEvent(userId, burning.get(userId)));
        }
    }
    
    public static void trySetUnoverlapId(MapNode node) {
        trySetUnoverlapId(node, false);
    }

    /**
     * 
     * @param node
     * @param jumpServerCheck 检查一下可能跳服的情况
     */
    public static void trySetUnoverlapId(MapNode node, boolean jumpServerCheck) {
        long id = node.getId();
        for (int j = 0; j < 100; j++) {
            for (int i = 0; i < 100; i++) {
                long ids[] = { MapNode.toId(MapNode.idToX(id) + i, MapNode.idToY(id) + j), MapNode.toId(MapNode.idToX(id) + i, MapNode.idToY(id) - j), MapNode.toId(MapNode.idToX(id) - i, MapNode
                        .idToY(id) + j), MapNode.toId(MapNode.idToX(id) - i, MapNode.idToY(id) - j) };
                for (long id2 : ids) {
                    Rect rect = node.getRect(id2);
                    if ((node.isCity() || node.isWorldBoss()) && !WorldMapRegionManager.instance.isNodeRegionOpen(rect)) {
                        continue;
                    } else if (jumpServerCheck && node.isCity() && node.getLevel() < GlobalConf.instance.getBlacklandLimitLevel()
                            && ( WorldMapManager.instance.isNodeInBlackLand(id2)
                                || WorldMapManager.instance.isRectIntersectBlackLand(rect))
                            )
                    {
                        // 防止跳服后的玩家落到黑土区域内  10级以内的玩家不能落在黑土区域内
                        continue;
                    } else if (WorldMapManager.instance.isClearRect(rect)) {
                        node.setId(id2);
                        return;
                    }
                }
            }
        }
    }

    void loadTroops() {
        List<Map> resultMap = dbTool.getList("select a.user_id, a.id*10000+a.server_id as id from troop_info a, user_info b where b.jumped_crosswar = 0 and a.user_id=b.id order by end_march_time",
                null);
        for (Map resultItem : resultMap) {
            long id = (Long) resultItem.get("id");
            long userId = (Long) resultItem.get("user_id");
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, id);
            recoverTroop(troopInfo);
        }
    }

    //    private void loadCrossTroops() {
    //        JdbcDBTool crossWarDbTool = CrossKingdomWarDbToolManager.instance.getDbTool();
    //        Integer attackServerId = (Integer) crossWarDbTool.getJdbcTemplate().query("select attack_server_id from cross_kingdom_war where start_time < ? and finish_time > ? and defend_server_id = ?",
    //                new Object[] { Time.nowLong(), Time.nowLong(), ConstantConfig.server_id }, new ResultSetExtractor() {
    //                    @Override
    //                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
    //                        if (rs.next()) {
    //                            return rs.getInt("attack_server_id");
    //                        }
    //                        return null;
    //                    }
    //                });
    //        loadOtherSvrTroops(attackServerId);
    //    }
    //
    //    private void loadSpaceWarTroops() {
    //        long now = Time.nowLong();
    //        JdbcDBTool crossWarDbTool = SpaceWarDbToolManager.instance.getDbTool();
    //        Integer otherServerId = (Integer) crossWarDbTool.getJdbcTemplate().query("select attack_server_id,defend_server_id from " + SpaceWar.EntryTableName
    //                + " where (start_time<? and finish_time>? and defend_server_id=?) or (start_time<? and finish_time>? and attack_server_id=?)", new Object[] { now, now, ConstantConfig.server_id, now,
    //                        now, ConstantConfig.server_id }, new ResultSetExtractor() {
    //                            @Override
    //                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
    //                                if (rs.next()) {
    //                                    int attackSvrId = rs.getInt("attack_server_id");
    //                                    int defendSvrId = rs.getInt("defend_server_id");
    //                                    if (attackSvrId == ConstantConfig.server_id) {
    //                                        return defendSvrId;
    //                                    }
    //                                    if (defendSvrId == ConstantConfig.server_id) {
    //                                        return attackSvrId;
    //                                    }
    //                                }
    //                                return null;
    //                            }
    //                        });
    //        loadOtherSvrTroops(otherServerId);
    //    }

    //    private void loadOtherSvrTroops(Integer serverId) {
    //        if (serverId != null && serverId > 0) {
    //            JdbcDBTool crossDBTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
    //            LoggerService.debug("worldloader load other svr troops " + serverId);
    //            List<Map> resultMap = crossDBTool.getList("select a.user_id,  a.id*10000+a.server_id as id  from troop_info a, user_info b where a.user_id = b.id and b.jumped_server_id in ("
    //                    + ConstantConfig.server_id + ") order by end_march_time", null);
    //
    //            for (Map resultItem : resultMap) {
    //                long id = (Long) resultItem.get("id");
    //                long userId = (Long) resultItem.get("user_id");
    //                TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, id);
    //                recoverTroop(troopInfo);
    //            }
    //        }
    //    }

    private void goOnMarching(TroopInfo troopInfo) {
        if (troopInfo.getStatus() != TroopStatus.marching) {
            TroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        }
        TroopService.instance.startTroop(troopInfo);
    }

    void recoverTroop(TroopInfo troopInfo) {
        try {
            if (troopInfo == null) {
                return;
            }
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
            switch (troopInfo.getStatus()) {
            case waitingAttack:
            case battle:
                TroopService.instance.safeRemove(troopInfo);
                break;
            case marching: {
                if (!BattleService.instance.isAttacking(troopInfo)) {
                    goOnMarching(troopInfo);
                } else {
                    if (troopInfo.inAllianceBoss()) {
                        goOnMarching(troopInfo);
                    } else {
                        TroopService.instance.safeRemove(troopInfo);
                    }
                }
                break;
            }
            case rallying: {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getRallyNodeId());
                if (!mapNode.isNpc()) {
                    TroopService.instance.safeRemove(troopInfo);
                } else {
                    TroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
                    if (troopInfo.isRallyLeader()) {
                        StartRallyMarchEvent event = new StartRallyMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getFromNodeId(),
                                troopInfo.getTimeLeft());
                        ScheduleEventManager.instance.submit(event);
                    }
                }
                break;
            }
            case stay: {
                switch (troopInfo.getMarchType()) {
                case attackAllianceNpc:
                case attack:
                    TroopService.instance.safeRemove(troopInfo);
                    break;
                case transport:
                case spy:
                case sendback:
                    goOnMarching(troopInfo);
                    break;
                case defence:
                    TroopService.instance.safeRemove(troopInfo);
                    break;
                case reinforce:
                    TroopService.instance.enterReinforceNode(troopInfo);
                    break;
                case farm:
                    if (node.isResourceNode()) {
                        FarmService.instance.recoverFarm(troopInfo);
                    } else {
                        TroopService.instance.withdraw(troopInfo);
                    }
                    break;
                case farmHighEnergeOre:
                    if (node.isHighEnergeOreNode()) {
                        FarmService.instance.recoverFarmHighEnergeOre(troopInfo);
                    } else {
                        TroopService.instance.withdraw(troopInfo);
                    }
                case allianceNpc:
                    goOnMarching(troopInfo);
                    break;
                case treasure:
                    if (node.isTreasureNode()) {
                        TreasureService.instance.recoverFarm(troopInfo);
                    } else {
                        TroopService.instance.withdraw(troopInfo);
                    }
                    break;
                default:
                    TroopService.instance.withdraw(troopInfo);
                    break;
                }
            }
            default:
                break;
            }
        } catch (Exception e) {
            LoggerService.error("recover troop failed, user " + troopInfo.getUserId() + ", troop id " + troopInfo.getId(), e);
            TroopService.instance.withdraw(troopInfo);
        }
    }

    private void loadWaterMonsterNodes() {
        WaterMonsterActivityConf conf = WaterMonsterActivityManager.instance.getCurrentActivity();
        if (conf != null && conf.isStarted() && !conf.isFinished()) {
            List<WaterMonsterNodeInfo> nodes = dbTool.findAll(WaterMonsterNodeInfo.class);
            for (WaterMonsterNodeInfo node : nodes) {
                try {
                    MapNodeManager.getInstance().createWaterMonsterNode(node.getNodeId(), node.getGid(), node.getLevel(), node.getId(), node.getHp(), node.getActivityId());
                } catch (RPCError rpcError) {
                    if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                        LoggerService.debug("load waterMonster node {} failed, ignore it", node.getNodeId());
                        dbTool.getJdbcTemplate().execute("delete from " + WaterMonsterNodeInfo.EntryTableName + " where id = " + node.getId());
                    } else {
                        throw rpcError;
                    }
                }
            }
        }
    }

    private void loadSummonMonsterNodes() {
        List<SummonMonsterNodeInfo> nodes = dbTool.findAll(SummonMonsterNodeInfo.class);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (SummonMonsterNodeInfo node : nodes) {
            try {
                MapNodeManager.getInstance().createSummonMonsterNode(node.getNodeId(), node.getGid(), node.getLevel(), node.getId(), node.getHp(), node.getSummonUser(), node.getAllianceId(), node
                        .getSummonTime());
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load summonMonster node {} failed, ignore it", node.getNodeId());
                    dbTool.getJdbcTemplate().execute("delete from " + SummonMonsterNodeInfo.EntryTableName + " where id = " + node.getId());
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    private void loadPveChapterNodes() {
        List<PveChapterNodeInfo> nodes = dbTool.findAll(PveChapterNodeInfo.class);
        for (PveChapterNodeInfo node : nodes) {
            try {
                MapNodeManager.getInstance().createPveChapterNode(node.getNodeId(), node.getGid(), node.getLevel(), node.getId());
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load PveChapterNodeInfo node {} failed, ignore it", node.getNodeId());
                    dbTool.getJdbcTemplate().execute("delete from " + PveChapterNodeInfo.EntryTableName + " where id = " + node.getId());
                } else {
                    throw rpcError;
                }
            }
        }
    }

    private void loadTreasureNodes() {
        List<TreasureNodeInfo> nodes = dbTool.findAll(TreasureNodeInfo.class);
        for (TreasureNodeInfo node : nodes) {
            try {
                MapNodeManager.getInstance().createTreasureNode(node.getNodeId(), node.getGid(), node.getLevel(), node.getId(), node.getSummonUser(), node.getAllianceId(), node.getSummonTime());
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load treasureNodeInfo node {} failed, ignore it", node.getNodeId());
                    dbTool.getJdbcTemplate().execute("delete from " + TreasureNodeInfo.EntryTableName + " where id = " + node.getId());
                } else {
                    throw rpcError;
                }
            }
        }
    }

    private void loadNpc6Nodes() {
        Npc6ActivityConf conf = Npc6ActivityManager.instance.getCurrentActivity();
        if (conf != null && conf.isStarted() && !conf.isFinished()) {
            List<Npc6NodeInfo> nodes = dbTool.findAll(Npc6NodeInfo.class);
            for (Npc6NodeInfo node : nodes) {
                try {
                    MapNodeManager.getInstance().createNpc6Node(node.getNodeId(), node.getGid(), node.getLevel(), node.getId(), node.getActivityId());
                } catch (RPCError rpcError) {
                    if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                        LoggerService.debug("load npc6 node {} failed, ignore it", node.getNodeId());
                        dbTool.getJdbcTemplate().execute("delete from " + Npc6NodeInfo.EntryTableName + " where id = " + node.getId());
                    } else {
                        throw rpcError;
                    }
                }
            }
        }
    }

    private void loadArtifactBossNodes() {
        if (ArtifactBossActivityManager.instance.hasValidAct()) {
            List<ArtifactBossNodeInfo> nodes = dbTool.findAll(ArtifactBossNodeInfo.class);
            for (ArtifactBossNodeInfo node : nodes) {
                try {
                    MapNodeManager.getInstance().createArtifactBossNode(node.getNodeId(), node.getGid(), node.getLevel(), node.getId(), node.getActivityId());
                } catch (RPCError rpcError) {
                    if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                        LoggerService.debug("load artifactBoss node {} failed, ignore it", node.getNodeId());
                        dbTool.getJdbcTemplate().execute("delete from " + ArtifactBossNodeInfo.EntryTableName + " where id = " + node.getId());
                    } else {
                        throw rpcError;
                    }
                }
            }
        } else {
            int count = dbTool.getJdbcTemplate().update("delete from " + ArtifactBossNodeInfo.EntryTableName);
            LoggerService.debug("no valid act! remove all artifact boss node!size=" + count);
        }
    }
    
    private void loadUserPetExploreEvents() {
        
        List<Map> resultMap = dbTool.getList("select id, user_id, gid, explore_end_time, explore_status from zombie_pet where id>0 and explore_status = ?", new Object[] { 1 });
        for (Map resultItem : resultMap) {
            long id = ((Number) resultItem.get("id")).longValue();
            long userId = ((Number) resultItem.get("user_id")).longValue();
            int finishTime = ((Number) resultItem.get("explore_end_time")).intValue();
            int gid = ((Number) resultItem.get("gid")).intValue();

            ScheduleEvent event = new FinishZombiePetExploreEvent(userId, gid, finishTime * Time.Second);
            if (ScheduleEventManager.instance.hasFuture(event.getId()))
                continue;
            ScheduleEventManager.instance.submit(event);
        }
    }
    
    void loadAllianceCarnivalCityNodes() {
        List<Map> resultMap = dbTool.getList("select alliance_id, gid, level, node_id, demolished,battle_id,last_attacker,expired_time,score from alliance_carnival_building", null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
            	loadAllianceCarnivalCityNode(resultItem);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load loadAllianceCarnivalCity node {} failed, ignore it", JsonUtils.toString(resultItem));
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }
    
    void loadAllianceCarnivalCityNode(Map resultItem) {
        long allianceId = ((Number) resultItem.get("alliance_id")).longValue();
        long nodeId = ((Number) resultItem.get("node_id")).longValue();
        int level = ((Number) resultItem.get("level")).intValue();
        int score = ((Number) resultItem.get("score")).intValue();
        boolean demolished = ((Number)resultItem.get("demolished")).intValue() == 1;
        if(!demolished) {
        	MapNodeManager.getInstance().createAllianceCarnivalCityNode(nodeId, allianceId, level, allianceId, score);
        	LoggerService.debug("loadAllianceCarnivalCityNode allianceId:{}, nodeId:{}",allianceId,nodeId);
        }
    }

}
