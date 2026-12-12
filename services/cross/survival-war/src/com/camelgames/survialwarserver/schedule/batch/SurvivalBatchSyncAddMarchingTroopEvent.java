package com.camelgames.survialwarserver.schedule.batch;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchAddMarchingTroop.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBatchAddMarchingTroop;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 用于合并给客户端发送消息的数量
 */
public class SurvivalBatchSyncAddMarchingTroopEvent extends SurvivalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop> orderMap = new ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop>();

    public SurvivalBatchSyncAddMarchingTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> oderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(oderIdxs);

        Map<Long, Response> userRespMap = Maps.newHashMap();// 没有联盟的根据watchUserId合并
        for (long orderId : oderIdxs) {
            ViewBatchAddMarchingTroop newTroop = orderMap.get(orderId);

            RPCBatchAddMarchingTroop.Response resp = null;
            resp = userRespMap.get(newTroop.watchUserId);
            if (resp == null) {
                resp = new RPCBatchAddMarchingTroop.Response();
                resp.userId = newTroop.watchUserId;
                SurvivalViewService.instance.fillResponseMessage(resp);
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
                if (oldTroop.marchingTroop.speedupData) {
                    if (newTroop.marchingTroop.speedupData) {
                        oldTroop.marchingTroop.arriveFrame = newTroop.marchingTroop.arriveFrame;
                    } else {
                        resp.datas.remove(oldTroop);
                        resp.datas.add(newTroop);
                    }
                } else {
                    if (newTroop.marchingTroop.speedupData) {
                        oldTroop.marchingTroop.arriveFrame = newTroop.marchingTroop.arriveFrame;
                    } else {
                        resp.datas.remove(oldTroop);
                        resp.datas.add(newTroop);
                    }
                }
            }
            orderMap.remove(orderId);
        }

        for (Entry<Long, Response> ent : userRespMap.entrySet()) {
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(ent.getKey());
            if (user.getViewportNodeId() != -1) {
                RequestContext.addWorldMessage(new WorldSurvivalMessage(user.getServerId(), ent.getValue()));
                LoggerService.trace("snapLog RPCBatchAddMarchingTroop: " + ent.getValue());
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, BattleTroopData troopData, SurvivalMapNode mapNode) {
        if (Bootstrap.isStarted() && WorldSurvivalWarManager.getInstance().isDelaySync(mapNode.getWarId())) {
            LoggerService.trace("BatchSyncAddMarchingTroopEvent " + JSON.toJSONString(watchUserIds) + "," + mapNode.getBattleId());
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
