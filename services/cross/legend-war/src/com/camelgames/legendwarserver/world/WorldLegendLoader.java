package com.camelgames.legendwarserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.legendwarserver.bean.LegendWarBuff;
import com.camelgames.legendwarserver.bean.LegendWarNodeAct;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarNodeNpc1;
import com.camelgames.legendwarserver.bean.LegendWarNodeNpc9;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.schedule.LegendFinishCityBuffEvent;
import com.camelgames.legendwarserver.schedule.LegendNpc9NodeFinishProtectEvent;
import com.camelgames.legendwarserver.schedule.LegendRefreshAllRamdonNodeEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.schedule.LegendStartRallyMarchEvent;
import com.camelgames.legendwarserver.schedule.LegendWarClearNodeEvent;
import com.camelgames.legendwarserver.schedule.LegendWarUpdateEvent;
import com.camelgames.legendwarserver.schedule.LegendWarUpdateNpc9ScoreEvent;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendSystemConfigService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class WorldLegendLoader {
    JdbcDBTool dbTool;
    WorldLegendEntityManager entityManager;
    static WorldLegendLoader instance;

    private static Set<Long> loadedWar = Sets.newHashSet();

    public class WarEventRecord {
        List<ScheduledFuture> directCloseFutures = new ArrayList<>(); //在活动结束以后可以直接关闭的Future
        LegendWarClearNodeEvent clearNodeEvent; // 删除节点的事件，需要保留下来确保所有节点真的清理干净了
        ScheduledFuture clearNodeFuture; //删除节点的future需要单独处理
    }

    private Map<Long, WarEventRecord> warEventMap = new ConcurrentHashMap<Long, WorldLegendLoader.WarEventRecord>();

    public WorldLegendLoader() {
        this.entityManager = WorldLegendEntityManager.instance;
        this.dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
    }

    public static WorldLegendLoader getInstance() {
        if (instance == null) {
            instance = new WorldLegendLoader();
        }
        return instance;
    }

    public void load() {
        int timeForStart = Time.nowInt() + 30 * 60;
        //在war正式开始之前30分钟才载入对应的warId
        List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select id from " + LegendWar.EntryTableName + " where battle_server_id=" + ConstantConfig.server_id + " and status!="
                        + LegendWarStatus.Finish.id() + " and status!=" + LegendWarStatus.Cancel.id() + " and (start_time < ? or fight1 < ?)",
                        new Object[] { timeForStart, timeForStart }, Long.class);
        for (long warId : warIds) {
            loadWar(warId);
        }

        if (LegendSystemConfigService.instance.isCloseWarEvent()) {
            List<Long> removedIdList = new ArrayList<>();
            for (long warId : loadedWar) {
                if (checkWarEvent(warId)) {
                    removedIdList.add(warId);
                }
            }
            loadedWar.removeAll(removedIdList);
        }
    }

    private boolean checkWarEvent(long warId) {
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
        if (war != null && war.getStatus() == LegendWarStatus.Finish && Time.nowInt() - war.getEndTime() > 30 * 60 && warEventMap.containsKey(warId)) {
            WarEventRecord r = warEventMap.get(warId);
            for (ScheduledFuture<?> f : r.directCloseFutures) {
                f.cancel(false);
            }
            r.directCloseFutures.clear();
            if (r.clearNodeEvent.hasClearNode()) {
                LoggerService.debug("war {} clearNodeEvent still has node to clear!", warId);
            } else {
                r.clearNodeFuture.cancel(false);
                warEventMap.remove(warId);
                LoggerService.debug("remove war {} event!");
                return true;
            }
        }
        return false;
    }


    public void loadWar(long warId) {
        if (loadedWar.contains(warId))
            return;
        WorldLegendEntityManager.instance.buildProcessor(warId);
        long time = Time.nowLong();
        LegendMapNodeManager.getInstance(warId).load();
        LoggerService.debug("loading static map completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadMapNodes(warId);
        LoggerService.debug("loading alliance completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadTroops(warId);
        LoggerService.debug("loading troops completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        WarEventRecord r = new WarEventRecord();

        r.directCloseFutures
                .add(LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendWarUpdateNpc9ScoreEvent(warId), Time.Second * 30, Time.Second * 10));
        r.directCloseFutures.add(LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendRefreshAllRamdonNodeEvent(warId), Time.Minute,
                Time.Second * GlobalConf.instance.getLegendWarRefreshNodeTime()));
        r.directCloseFutures.add(LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendWarUpdateEvent(warId), Time.Second, Time.Second));
        LegendWarClearNodeEvent clearNodeEvent = new LegendWarClearNodeEvent(warId);
        r.clearNodeEvent = clearNodeEvent;
        r.clearNodeFuture = LegendScheduleEventManager.instance.submitWithFixedDelay(clearNodeEvent, Time.Second * 30, Time.Second * 5);
        r.directCloseFutures
                .add(LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendNpc9NodeFinishProtectEvent(warId), Time.Second, Time.Second));
        LoggerService.debug("loading war event completed, used " + (Time.nowLong() - time) + " ms.");

        loadedWar.add(warId);
        warEventMap.put(warId, r);
    }

    private void loadMapNodes(long warId) {
        long time = Time.nowLong();
        time = Time.nowLong();
        // loadNpc9Nodes(warId);
        // LoggerService.debug("loading npc9 node completed, used " + (Time.nowLong() - time) + " ms.");
        // time = Time.nowLong();
        // loadNpc1Nodes(warId);
        // LoggerService.debug("loading npc1 node completed, used " +
        // (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadNpcActNodes(warId);
        LoggerService.debug("loading act node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadCityNodes(warId);
        LoggerService.debug("loading city node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadBuffs(warId);
        LoggerService.debug("loading buff completed, used " + (Time.nowLong() - time) + " ms.");
    }

    private void loadNpc1Nodes(long warId) {
        List<Map> resultMap = dbTool.getList("select id, node_id, level, gid from " + LegendWarNodeNpc1.EntryTableName + " where war_id=" + warId, null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                long id = ((Number) resultItem.get("id")).longValue();
                long nodeId = ((Number) resultItem.get("node_id")).longValue();
                int level = ((Number) resultItem.get("level")).intValue();
                int gid = ((Number) resultItem.get("gid")).intValue();
                LegendMapNodeManager.getInstance(warId).createNpc1Node(nodeId, warId, gid, level, id);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load npc node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from " + LegendWarNodeNpc9.EntryTableName + " where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    private void loadNpc9Nodes(long warId) {
        List<Map> resultMap = dbTool.getList("select id, node_id, level, gid, shield from " + LegendWarNodeNpc9.EntryTableName + " where war_id=" + warId, null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                long id = ((Number) resultItem.get("id")).longValue();
                long nodeId = ((Number) resultItem.get("node_id")).longValue();
                int level = ((Number) resultItem.get("level")).intValue();
                int gid = ((Number) resultItem.get("gid")).intValue();
                long shield = ((Number) resultItem.get("shield")).longValue();
                LegendMapNodeManager.getInstance(warId).createNpc9Node(nodeId, warId, gid, level, id, shield);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load npc node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from " + LegendWarNodeNpc9.EntryTableName + " where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    void loadCityNodes(long warId) {
        LegendWar war = LegendService.instance.findLegendWar(warId);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        List<Map> retryList = new ArrayList<Map>();

        List<Map> resultMap = dbTool.getList("select user_id as k, expire_time as v from " + LegendWarBuff.EntryTableName + " where war_id=? and gid=? and status=?", new Object[] { warId,
                GlobalType.itemLWFog.id(), war.getStatus().id() });
        Map<Long, Long> fogMap = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("k")).longValue();
            long time = ((Number) resultItem.get("v")).longValue();
            fogMap.put(userId, time);
        }

        resultMap = dbTool.getList("select user_id as k, expire_time as v from " + LegendWarBuff.EntryTableName + " where war_id=? and gid=? and status=?", new Object[] { warId,
                GlobalType.itemLWProtect.id(), war.getStatus().id() });
        Map<Long, Long> shieldMap = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("k")).longValue();
            long time = ((Number) resultItem.get("v")).longValue();
            shieldMap.put(userId, time);
        }

        resultMap = dbTool.getList("select user_id, node_id, max_hp, cur_hp, shield, fog, city_level from " + LegendWarNodeCity.EntryTableName + " where war_id=" + warId + " and node_id>"
                + LegendWarNodeCity.NoneCityNodeId, new Object[] {});
        for (Map resultItem : resultMap) {
            try {
                loadCityNode(resultItem, warId, fogMap, shieldMap);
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
            loadCityNode(resultItem, warId, fogMap, shieldMap);
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    private void loadCityNode(Map resultItem, long warId, Map<Long, Long> fogMap, Map<Long, Long> shieldMap) {
        long userId = ((Number) resultItem.get("user_id")).longValue();
        long cityNodeId = ((Number) resultItem.get("node_id")).longValue();
        int maxHp = ((Number) resultItem.get("max_hp")).intValue();
        int curHp = ((Number) resultItem.get("cur_hp")).intValue();
        int citylevel = ((Number) resultItem.get("city_level")).intValue();
        long fog = fogMap.containsKey(userId) ? fogMap.get(userId) : 0;
        long shield = shieldMap.containsKey(userId) ? shieldMap.get(userId) : 0;

        LegendCityNode mapNode = (LegendCityNode) LegendMapNodeManager.getInstance(warId).createCityNode(cityNodeId, warId, userId, citylevel, maxHp, curHp, fog, shield, true);
        mapNode.setCurHp(curHp);
    }

    private void loadBuffs(long warId) {
        List<LegendWarBuff> buffs = dbTool.findAll(LegendWarBuff.class);
        for (LegendWarBuff buff : buffs) {
            if (buff.isExpired()) {
                dbTool.delete(buff);
            } else {
                LegendScheduleEventManager.instance.submit(new LegendFinishCityBuffEvent(buff));
            }
        }
    }

    private void loadNpcActNodes(long warId) {
        List<Map> resultMap = dbTool.getList("select id, node_id, level, gid,hp from " + LegendWarNodeAct.EntryTableName + " where war_id=" + warId, null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                long id = ((Number) resultItem.get("id")).longValue();
                long nodeId = ((Number) resultItem.get("node_id")).longValue();
                int level = ((Number) resultItem.get("level")).intValue();
                int gid = ((Number) resultItem.get("gid")).intValue();
                double hp = ((Number) resultItem.get("hp")).doubleValue();
                LegendMapNodeManager.getInstance(warId).createNpcActNode(nodeId, warId, gid, level, id, hp);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load act node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from " + LegendWarNodeAct.EntryTableName + " where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    public static void trySetUnoverlapId(LegendMapNode node) {
        long id = node.getId();
        for (int j = 0; j < 100; j++) {
            for (int i = 0; i < 100; i++) {
                long ids[] = { LegendMapNode.toId(LegendMapNode.idToX(id) + i, LegendMapNode.idToY(id) + j), LegendMapNode.toId(LegendMapNode.idToX(id) + i, LegendMapNode.idToY(id) - j), LegendMapNode
                        .toId(LegendMapNode.idToX(id) - i, LegendMapNode.idToY(id) + j), LegendMapNode.toId(LegendMapNode.idToX(id) - i, LegendMapNode.idToY(id) - j) };
                for (long id2 : ids) {
                    if (WorldLegendMapManager.instance.isClearRect(node.getRect(id2), node.getWarId())) {
                        node.setId(id2);
                        return;
                    }
                }
            }
        }
    }

    void loadTroops(long warId) {
        List<Long> troopIds = dbTool.getJdbcTemplate().queryForList("select id from " + LegendWarTroop.EntryName + " where war_id=" + warId + " order by end_march_time", Long.class);
        for (long troopId : troopIds) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            recoverTroop(troopInfo);
        }
    }

    private void goOnMarching(LegendWarTroop troopInfo) {
        if (troopInfo.getStatus() != TroopStatus.marching) {
            LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        }
        LegendTroopService.instance.startTroop(troopInfo);
    }

    void recoverTroop(LegendWarTroop troopInfo) {
        try {
            if (troopInfo == null) {
                return;
            }
            LegendMapNode node = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            switch (troopInfo.getStatus()) {
            case waitingAttack:
            case battle:
                LegendTroopService.instance.safeRemove(troopInfo);
                break;
            case marching: {
                if (!LegendBattleService.instance.isAttacking(troopInfo)) {
                    goOnMarching(troopInfo);
                } else {
                    LegendTroopService.instance.safeRemove(troopInfo);
                }
                break;
            }
            case rallying: {
                LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
                if (!mapNode.isNpc()) {
                    LegendTroopService.instance.safeRemove(troopInfo);
                } else {
                    LegendTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
                    LegendStartRallyMarchEvent event = new LegendStartRallyMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getFromNodeId(), troopInfo.getTimeLeft(), troopInfo
                            .getWarId());
                    LegendScheduleEventManager.instance.submit(event);
                }
                break;
            }
            case stay: {
                switch (troopInfo.getMarchType()) {
                case attack:
                    LegendTroopService.instance.safeRemove(troopInfo);
                    break;
                case spy:
                case sendback:
                    goOnMarching(troopInfo);
                    break;
                case defence:
                    LegendTroopService.instance.safeRemove(troopInfo);
                    break;
                case reinforce:
                    LegendTroopService.instance.enterReinforceNode(troopInfo);
                    break;
                default:
                    LegendTroopService.instance.withdraw(troopInfo);
                    break;
                }
            }
            default:
                break;
            }
        } catch (Exception e) {
            LoggerService.error("recover troop failed, user " + troopInfo.getUserId() + ", troop id {} " + troopInfo.getId(), e);
            LegendTroopService.instance.withdraw(troopInfo);
        }
    }

}
