package com.camelgames.doomsdayserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBatchAddMarchingTroop;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 用于合并给客户端发送消息的数量
 */
public class BatchSyncAddMarchingTroopEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop> orderMap = new ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop>();

    public BatchSyncAddMarchingTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> oderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(oderIdxs);

        Map<Long, RPCBatchAddMarchingTroop.Response> userRespMap = Maps.newHashMap();// 没有联盟的根据watchUserId合并
        for (long orderId : oderIdxs) {
            ViewBatchAddMarchingTroop newTroop = orderMap.get(orderId);

            RPCBatchAddMarchingTroop.Response resp = null;
            resp = userRespMap.get(newTroop.watchUserId);
            if (resp == null) {
                resp = new RPCBatchAddMarchingTroop.Response();
                ViewService.instance.fillResponseMessage(resp);
                userRespMap.put(newTroop.watchUserId, resp);
            }
            ViewBatchAddMarchingTroop oldTroop = null;
            for (ViewBatchAddMarchingTroop temp : resp.datas) {
                if (temp.battleId == newTroop.battleId && temp.troopId == newTroop.troopId) {
                    oldTroop = temp;
                    break;
                }
            }
            if (oldTroop == null) {
                resp.datas.add(newTroop);
            } else {
                if (newTroop.marchingTroop.speedupData) {
                    oldTroop.marchingTroop.arriveFrame = newTroop.marchingTroop.arriveFrame;
                } else {
                    resp.datas.remove(oldTroop);
                    resp.datas.add(newTroop);
                }
            }
            orderMap.remove(orderId);
        }

        for (Entry<Long, RPCBatchAddMarchingTroop.Response> ent : userRespMap.entrySet()) {
            WorldMessageManager.instance.send(ent.getKey(), ent.getValue());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(List<Long> watchUserIds, BattleTroopData troopData, MapNode mapNode) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncAddMarchingTroopEvent " + JSON.toJSONString(watchUserIds) + "," + mapNode.getBattleId());
            if (troopData.userId == null) {
                LoggerService.error("BatchSyncAddMarchingTroopEvent troopData.userId is null!! troopData = {}", troopData);
            }
            for (long watchUserId : watchUserIds) {
                ViewBatchAddMarchingTroop view = new ViewBatchAddMarchingTroop();
                view.watchUserId = watchUserId;
                view.marchingTroop = troopData;
                view.troopId = troopData.troopId;
                view.battleId = mapNode.getBattleId();
                orderMap.put(orderIdx.incrementAndGet(), view);
            }
        }
    }

}
