package com.camelgames.expeditionwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarBuff;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeBase;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeMine;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.schedule.ExpeditionBaseNodeFinishProtectEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionFinishCityBuffEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionRefreshAllRamdonNodeEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEventManager;
import com.camelgames.expeditionwarserver.schedule.ExpeditionStartRallyMarchEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionWarClearNodeEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionWarUpdateEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionWarUpdateNodeEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionWarUpdateScoreEvent;
import com.camelgames.expeditionwarserver.service.ExpeditionBaseNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class WorldExpeditionLoader {
    JdbcDBTool dbTool;
    WorldExpeditionEntityManager entityManager;
    static WorldExpeditionLoader instance;

    private static Set<Long> loadedWar = Sets.newHashSet();

    public WorldExpeditionLoader() {
        this.entityManager = WorldExpeditionEntityManager.instance;
        this.dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
    }

    public static WorldExpeditionLoader getInstance() {
        if (instance == null) {
            instance = new WorldExpeditionLoader();
        }
        return instance;
    }

    public void load() {
        List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select id from " + ExpeditionWar.EntryTableName + " where battle_server_id=" + ConstantConfig.server_id + " and war_status!="
                + ExpeditionWarStatus.Finish.id() + " and war_status!=" + ExpeditionWarStatus.Cancel.id(), Long.class);
        for (long warId : warIds) {
            loadWar(warId);
        }
    }

    public void loadWar(long warId) {
        if (loadedWar.contains(warId))
            return;
        WorldExpeditionEntityManager.instance.buildProcessor(warId);
        long time = Time.nowLong();
        ExpeditionMapNodeManager.getInstance(warId).load();
        LoggerService.debug("loading static map completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadMapNodes(warId);
        LoggerService.debug("loading alliance completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadTroops(warId);
        LoggerService.debug("loading troops completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();

        ExpeditionScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionWarUpdateScoreEvent(warId), Time.Second * 30, Time.Second * 10);
        ExpeditionScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionRefreshAllRamdonNodeEvent(warId), Time.Minute, Time.Second * 2);
        ExpeditionScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionWarUpdateEvent(warId), Time.Second, Time.Second);
        ExpeditionScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionWarClearNodeEvent(warId), Time.Second * 30, Time.Second * 5);
        ExpeditionScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionBaseNodeFinishProtectEvent(warId), Time.Second, Time.Second);
        ExpeditionScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionWarUpdateNodeEvent(warId), Time.Second * 30, Time.Second * 5);
        LoggerService.debug("loading war event completed, used " + (Time.nowLong() - time) + " ms.");

        loadedWar.add(warId);
    }

    private void loadMapNodes(long warId) {
        long time = Time.nowLong();
        time = Time.nowLong();
        loadFixNodes(warId);
        LoggerService.debug("loading fix node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadMineNode(warId);
        LoggerService.debug("loading mine node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadCityNodes(warId);
        LoggerService.debug("loading city node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadBuffs(warId);
        LoggerService.debug("loading buff completed, used " + (Time.nowLong() - time) + " ms.");
    }

    void loadCityNodes(long warId) {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        List<Map> retryList = new ArrayList<Map>();

        List<Map> resultMap = dbTool.getList("select user_id as k, expire_time as v from " + ExpeditionWarBuff.EntryTableName + " where war_id=? and gid=? and status=?", new Object[] { warId,
                GlobalType.itemEWFog.id(), war.getWarStatus().id() });
        Map<Long, Long> fogMap = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("k")).longValue();
            long time = ((Number) resultItem.get("v")).longValue();
            fogMap.put(userId, time);
        }

        resultMap = dbTool.getList("select user_id as k, expire_time as v from " + ExpeditionWarBuff.EntryTableName + " where war_id=? and gid=? and status=?", new Object[] { warId,
                GlobalType.itemEWProtect.id(), war.getWarStatus().id() });
        Map<Long, Long> shieldMap = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("k")).longValue();
            long time = ((Number) resultItem.get("v")).longValue();
            shieldMap.put(userId, time);
        }

        resultMap = dbTool.getList("select user_id, node_id, max_hp, cur_hp, city_level from " + ExpeditionWarNodeCity.EntryTableName + " where war_id=" + warId + " and node_id>"
                + ExpeditionWarNodeCity.NoneCityNodeId, new Object[] {});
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

        ExpeditionCityNode mapNode = (ExpeditionCityNode) ExpeditionMapNodeManager.getInstance(warId).createCityNode(cityNodeId, warId, userId, citylevel, maxHp, curHp, fog, shield, true);
        mapNode.setCurHp(curHp);
    }

    private void loadBuffs(long warId) {
        List<ExpeditionWarBuff> buffs = dbTool.findAll(ExpeditionWarBuff.class);
        for (ExpeditionWarBuff buff : buffs) {
            if (buff.isExpired()) {
                dbTool.delete(buff);
            } else {
                ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishCityBuffEvent(buff));
            }
        }
    }

    private void loadMineNode(long warId) {
        List<Map> resultMap = dbTool.getList("select id, node_id, level, gid, create_time from " + ExpeditionWarNodeMine.EntryTableName + " where war_id=" + warId, null);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                long id = ((Number) resultItem.get("id")).longValue();
                long nodeId = ((Number) resultItem.get("node_id")).longValue();
                int level = ((Number) resultItem.get("level")).intValue();
                int gid = ((Number) resultItem.get("gid")).intValue();
                long createTime = ((Number) resultItem.get("create_time")).longValue();
                long recreateTime = GlobalConf.instance.getExpeditionWarPointRefreshTime() * Time.Second;
                ExpeditionMapNodeManager.getInstance(warId).createMineNode(nodeId, warId, gid, level, id, createTime,createTime + recreateTime);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load mine node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from " + ExpeditionWarNodeMine.EntryTableName + " where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    public static void trySetUnoverlapId(ExpeditionMapNode node) {
        long id = node.getId();
        for (int j = 0; j < 100; j++) {
            for (int i = 0; i < 100; i++) {
                long ids[] = { ExpeditionMapNode.toId(ExpeditionMapNode.idToX(id) + i, ExpeditionMapNode.idToY(id) + j), ExpeditionMapNode.toId(ExpeditionMapNode.idToX(id) + i, ExpeditionMapNode
                        .idToY(id) - j), ExpeditionMapNode.toId(ExpeditionMapNode.idToX(id) - i, ExpeditionMapNode.idToY(id) + j), ExpeditionMapNode.toId(ExpeditionMapNode.idToX(id) - i,
                                ExpeditionMapNode.idToY(id) - j) };
                for (long id2 : ids) {
                    if (WorldExpeditionMapManager.instance.isClearRect(node.getRect(id2), node.getWarId())) {
                        node.setId(id2);
                        return;
                    }
                }
            }
        }
    }

    void loadTroops(long warId) {
        List<Long> troopIds = dbTool.getJdbcTemplate().queryForList("select id from " + ExpeditionWarTroop.EntryName + " where war_id=" + warId + " order by end_march_time", Long.class);
        for (long troopId : troopIds) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
            recoverTroop(troopInfo);
        }
    }

    private void goOnMarching(ExpeditionWarTroop troopInfo) {
        if (troopInfo.getStatus() != TroopStatus.marching) {
            ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        }
        ExpeditionTroopService.instance.startTroop(troopInfo);
    }

    void recoverTroop(ExpeditionWarTroop troopInfo) {
        try {
            if (troopInfo == null) {
                return;
            }
            ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            switch (troopInfo.getStatus()) {
            case waitingAttack:
            case battle:
                ExpeditionTroopService.instance.safeRemove(troopInfo);
                break;
            case marching: {
                if (!ExpeditionBattleService.instance.isAttacking(troopInfo)) {
                    goOnMarching(troopInfo);
                } else {
                    ExpeditionTroopService.instance.safeRemove(troopInfo);
                }
                break;
            }
            case rallying: {
                ExpeditionTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
                ExpeditionStartRallyMarchEvent event = new ExpeditionStartRallyMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getFromNodeId(), troopInfo.getTimeLeft(), troopInfo
                        .getWarId());
                ExpeditionScheduleEventManager.instance.submit(event);
                break;
            }
            case stay: {
                switch (troopInfo.getMarchType()) {
                case attack:
                    ExpeditionTroopService.instance.safeRemove(troopInfo);
                    break;
                case spy:
                case sendback:
                    goOnMarching(troopInfo);
                    break;
                case defence:
                    ExpeditionTroopService.instance.safeRemove(troopInfo);
                    break;
                case reinforce:
                    ExpeditionTroopService.instance.enterReinforceNode(troopInfo);
                    break;
                default:
                    ExpeditionTroopService.instance.withdraw(troopInfo);
                    break;
                }
            }
            default:
                break;
            }
        } catch (Exception e) {
            LoggerService.error("recover troop failed, user " + troopInfo.getUserId() + ", troop id {} " + troopInfo.getId(), e);
            ExpeditionTroopService.instance.withdraw(troopInfo);
        }
    }

    private void loadFixNodes(long warId) {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (!ExpeditionBaseNodeService.instance.isInitExpeditionBaseNode(warId)) {
            List<Integer> buff1List = getShuffleBuffList();
            List<Integer> buff2List = getShuffleBuffList();
            List<Integer> buff3List = getShuffleBuffList();
            Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getExpeditionWarMapFixNodeConfigs();
            for (MapFixNodeConf conf : confs.values()) {
                int gid = conf.getGid();
                MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
                for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                    long nodeId = ExpeditionMapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);
                    ExpeditionWarNodeBase node = new ExpeditionWarNodeBase();
                    node.setNodeId(nodeId);
                    node.setWarId(warId);
                    node.setGid(gid);
                    if (gid == GlobalType.mapExpeditionBuffTower.id()) {
                        node.setBuff1(buff1List.remove(0));
                        node.setBuff2(buff2List.remove(0));
                        node.setBuff3(buff3List.remove(0));
                    }
                    ExpeditionBaseNodeService.instance.createBaseNode(node);
                }
            }
        }
        List<ExpeditionWarNodeBase> baseNodes = ExpeditionBaseNodeService.instance.findBaseNodes(warId);
        for (ExpeditionWarNodeBase baseNode : baseNodes) {
            ExpeditionMapNodeManager.getInstance(warId).createBaseTowerNode(baseNode.getNodeId(), warId, baseNode.getGid(), baseNode.getLevel(), baseNode.getId(), baseNode.getBuff1(), baseNode
                    .getBuff2(), baseNode.getBuff3());
        }
    }

    private List<Integer> getShuffleBuffList() {
        List<Integer> list = Lists.newArrayList(ConfigManager.getInstance().getExpeditionBuffConfMap().keySet());
        Collections.shuffle(list);
        return list;
    }

}
