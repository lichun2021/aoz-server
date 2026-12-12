package com.camelgames.royalwarserver.world;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.royalwarserver.bean.RoyalWarBuff;
import com.camelgames.royalwarserver.bean.RoyalWarNodeAct;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.schedule.RoyalFinishCityBuffEvent;
import com.camelgames.royalwarserver.schedule.RoyalRefreshActNodeEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.schedule.RoyalWarClearNodeEvent;
import com.camelgames.royalwarserver.schedule.RoyalWarUpdateEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalBigMapManager;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class WorldRoyalLoader {
    JdbcDBTool dbTool;
    WorldRoyalEntityManager entityManager;
    static WorldRoyalLoader instance;

    private static Set<Long> loadedWar = Sets.newHashSet();

    public WorldRoyalLoader() {
        this.entityManager = WorldRoyalEntityManager.instance;
        this.dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
    }

    public static WorldRoyalLoader getInstance() {
        if (instance == null) {
            instance = new WorldRoyalLoader();
        }
        return instance;
    }

    public void load() {
        List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select id from " + RoyalWar.EntryTableName + " where battle_server_id=" + ConstantConfig.server_id +
                        " and preview_time<=" + Time.nowInt() + " and endview_time>=" + Time.nowInt(),
                Long.class);
        for (long warId : warIds) {
            loadWar(warId);
        }
    }

    public void loadWar(long warId) {
        if (loadedWar.contains(warId))
            return;
        WorldRoyalEntityManager.instance.buildProcessor(warId);
        long time = Time.nowLong();
        for (int i = 1; i <= 7; i++) {
            RoyalMapNodeManager.getInstance(warId, i).load();
            LoggerService.debug("loading warId=" + warId + " battle field " + i + " static map completed, used " + (Time.nowLong() - time) + " ms.");
            time = Time.nowLong();
            loadMapNodes(warId, i);
            LoggerService.debug("loading warId=" + warId + " alliance completed, used " + (Time.nowLong() - time) + " ms.");
            time = Time.nowLong();
            loadTroops(warId, i);
            LoggerService.debug("loading warId=" + warId + " troops completed, used " + (Time.nowLong() - time) + " ms.");
        }
        //大地图寻路的数据依赖于区域数据获取，所以需要在MapNodeManager load以后
        RoyalBigMapManager.instance.onBootstrap();

        RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalWarUpdateEvent(warId), Time.Second, Time.Second);
        RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalWarClearNodeEvent(warId), Time.Second * 30, Time.Second * 5);

        // 设置刷怪
        RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalRefreshActNodeEvent(warId), Time.Second, Time.Second * 5);


        LoggerService.debug("loading war event completed, used " + (Time.nowLong() - time) + " ms.");

        loadedWar.add(warId);
    }

    void loadTroops(long warId, int battleField) {
        List<Long> troopIds = dbTool.getJdbcTemplate().queryForList("select id from " + RoyalWarTroop.EntryName +
                " where war_id=" + warId + " and battle_field=" + battleField + " order by end_march_time", Long.class);
        for (long troopId : troopIds) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
            recoverTroop(troopInfo);
        }
    }

    private void goOnMarching(RoyalWarTroop troopInfo) {
        if (troopInfo.getStatus() != TroopStatus.marching) {
            RoyalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        }
        RoyalTroopService.instance.startTroop(troopInfo);
    }

    void recoverTroop(RoyalWarTroop troopInfo) {
        try {
            if (troopInfo == null) {
                return;
            }
            RoyalMapNode node = RoyalMapNodeManager.getInstance(troopInfo.getWarId(), troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
            switch (troopInfo.getStatus()) {
                case waitingAttack:
                case battle:
                    RoyalTroopService.instance.safeRemove(troopInfo);
                    break;
                case marching: {
                    if (!RoyalBattleService.instance.isAttacking(troopInfo)) {
                        goOnMarching(troopInfo);
                    } else {
                        RoyalTroopService.instance.safeRemove(troopInfo);
                    }
                    break;
                }
                case stay: {
                    switch (troopInfo.getMarchType()) {
                        case attack:
                            break;
                        case spy:
                        case sendback:
                            goOnMarching(troopInfo);
                            break;
                        case defence:
                            RoyalTroopService.instance.safeRemove(troopInfo);
                            break;
                        case reinforce:
                            RoyalTroopService.instance.enterReinforceNode(troopInfo);
                            break;
                        default:
                            RoyalTroopService.instance.withdraw(troopInfo);
                            break;
                    }
                }
                default:
                    break;
            }
        } catch (Exception e) {
            LoggerService.error("recover troop failed, user " + troopInfo.getUserId() + ", troop id {} " + troopInfo.getId(), e);
            RoyalTroopService.instance.withdraw(troopInfo);
        }
    }

    private void loadMapNodes(long warId, int battleField) {
        long time = Time.nowLong();
        loadNpcActNodes(warId, battleField);
        LoggerService.debug("loading act node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadCityNodes(warId, battleField);
        LoggerService.debug("loading city node completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadBuffs(warId, battleField);
        LoggerService.debug("loading buff completed, used " + (Time.nowLong() - time) + " ms.");
    }

    private void loadBuffs(long warId, int battleField) {
        List<RoyalWarBuff> buffs = dbTool.findAll(RoyalWarBuff.class);
        for (RoyalWarBuff buff : buffs) {
            if (buff.isExpired()) {
                dbTool.delete(buff);
            } else {
                RoyalScheduleEventManager.instance.submit(new RoyalFinishCityBuffEvent(buff));
            }
        }
    }

    void loadCityNodes(long warId, int battleField) {
        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        List<Map> retryList = new ArrayList<Map>();

        List<Map> resultMap = dbTool.getList("select user_id as k, expire_time as v from " + RoyalWarBuff.EntryTableName + " where war_id=? and gid=?", new Object[] { warId,
                GlobalType.itemRWFog.id()});
        Map<Long, Long> fogMap = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("k")).longValue();
            long time = ((Number) resultItem.get("v")).longValue();
            fogMap.put(userId, time);
        }

        resultMap = dbTool.getList("select user_id as k, expire_time as v from " + RoyalWarBuff.EntryTableName + " where war_id=? and gid=?", new Object[] { warId,
                GlobalType.itemRWProtect.id()});
        Map<Long, Long> shieldMap = Maps.newHashMap();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("k")).longValue();
            long time = ((Number) resultItem.get("v")).longValue();
            shieldMap.put(userId, time);
        }

        resultMap = dbTool.getList("select user_id, node_id, max_hp, cur_hp, shield, fog, city_level from " + RoyalWarNodeCity.EntryTableName
                + " where war_id=" + warId + " and battle_field=" + battleField + " and node_id>" + RoyalWarNodeCity.NoneCityNodeId, new Object[] {});
        for (Map resultItem : resultMap) {
            try {
                loadCityNode(resultItem, warId, battleField, fogMap, shieldMap);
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
            loadCityNode(resultItem, warId, battleField, fogMap, shieldMap);
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    private void loadCityNode(Map resultItem, long warId, int battleField, Map<Long, Long> fogMap, Map<Long, Long> shieldMap) {
        long userId = ((Number) resultItem.get("user_id")).longValue();
        long cityNodeId = ((Number) resultItem.get("node_id")).longValue();
        int maxHp = ((Number) resultItem.get("max_hp")).intValue();
        int curHp = ((Number) resultItem.get("cur_hp")).intValue();
        int citylevel = ((Number) resultItem.get("city_level")).intValue();

        RoyalCityNode mapNode = (RoyalCityNode) RoyalMapNodeManager.getInstance(warId, battleField).createCityNode(cityNodeId, warId, battleField, userId, citylevel, maxHp, curHp, true);
        mapNode.setCurHp(curHp);
    }

    private void loadNpcActNodes(long warId, int battleField) {
        List<Map> resultMap = dbTool.getList("select id, node_id, level, gid, hp, expire_time, status from " + RoyalWarNodeAct.EntryTableName
                + " where war_id=" + warId + " and battle_field=" + battleField, new Object[] {});
        boolean oldValue = ConstantConfig.relocate_overlap;
        ConstantConfig.relocate_overlap = false;
        for (Map resultItem : resultMap) {
            try {
                long id = ((Number) resultItem.get("id")).longValue();
                long nodeId = ((Number) resultItem.get("node_id")).longValue();
                int level = ((Number) resultItem.get("level")).intValue();
                int gid = ((Number) resultItem.get("gid")).intValue();
                double hp = ((Number) resultItem.get("hp")).doubleValue();
                int expireTime = ((Number) resultItem.get("expire_time")).intValue();
                RoyalWarStatus status = IdEnum.get(RoyalWarStatus.class, ((Number) resultItem.get("status")).intValue());
                RoyalMapNodeManager.getInstance(warId, battleField).createNpcActNode(nodeId, warId, battleField, gid, level, id, hp, expireTime, status);
            } catch (RPCError rpcError) {
                if (rpcError.getCode() == RPCErrorType.ErrorMapNodeOverlap.id()) {
                    LoggerService.debug("load act node {} failed, ignore it", JsonUtils.toString(resultItem));
                    long id = ((Number) resultItem.get("id")).longValue();
                    dbTool.getJdbcTemplate().execute("delete from " + RoyalWarNodeAct.EntryTableName + " where id = " + id);
                } else {
                    throw rpcError;
                }
            }
        }
        ConstantConfig.relocate_overlap = oldValue;
    }

    public static void trySetUnoverlapId(RoyalMapNode node) {
        long id = node.getId();
        for (int j = 0; j < 100; j++) {
            for (int i = 0; i < 100; i++) {
                long ids[] = { RoyalMapNode.toId(RoyalMapNode.idToX(id) + i, RoyalMapNode.idToY(id) + j), RoyalMapNode.toId(RoyalMapNode.idToX(id) + i, RoyalMapNode.idToY(id) - j), RoyalMapNode
                        .toId(RoyalMapNode.idToX(id) - i, RoyalMapNode.idToY(id) + j), RoyalMapNode.toId(RoyalMapNode.idToX(id) - i, RoyalMapNode.idToY(id) - j) };
                for (long id2 : ids) {
                    if (WorldRoyalMapManager.instance.isClearRect(node.getRect(id2), node.getWarId(), node.getBattleField())) {
                        node.setId(id2);
                        return;
                    }
                }
            }
        }
    }
}
