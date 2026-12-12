package com.camelgames.expeditionwarserver.schedule.batch;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEvent;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBatchAddMarchingTroop;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 用于合并给客户端发送消息的数量
 */
public class ExpeditionBatchSyncAddMarchingTroopEvent extends ExpeditionScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop> orderMap = new ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop>();

    public ExpeditionBatchSyncAddMarchingTroopEvent() {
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
                resp.userId = newTroop.watchUserId;
                ExpeditionViewService.instance.fillResponseMessage(resp);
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
            RequestContext.addWorldMessage(new WorldExpeditionMessage(WorldExpeditionUserManager.getInstance().getUserRead(ent.getKey()).getServerId(), ent.getValue()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, BattleTroopData troopData, ExpeditionMapNode mapNode) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncAddMarchingTroopEvent " + JSON.toJSONString(watchUserIds) + "," + mapNode.getBattleId());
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
