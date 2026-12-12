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
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapMarchTroop;
import com.camelgames.doomsdayserver.schedule.batch.DelayMapMarchTroop;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 用于合并给客户端发送消息的数量
 */
public class ExpeditionBatchSyncMapDataTroopEvent extends ExpeditionScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapMarchTroop> orderMap = new ConcurrentSkipListMap<Long, DelayMapMarchTroop>();

    public ExpeditionBatchSyncMapDataTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCEWSyncMapData.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapMarchTroop newData = orderMap.get(orderId);

            RPCEWSyncMapData.Response resp = userRespMap.get(newData.watchUserId);
            if (resp == null) {
                resp = new RPCEWSyncMapData.Response();
                resp.mapData = new ViewMapData();
                resp.mapData.additive = true;
                resp.userId = newData.watchUserId;
                ExpeditionViewService.instance.fillResponseMessage(resp);
                userRespMap.put(newData.watchUserId, resp);
            }
            ViewMapData mapData = resp.mapData;
            ViewMapMarchTroop newTroop = newData.updateMarchTroop;
            if (newTroop != null) {
                ViewMapMarchTroop oldTroop = null;
                for (ViewMapMarchTroop troop : mapData.getTroops()) {
                    if (troop.id == newTroop.id) {
                        oldTroop = troop;
                    }
                }
                if (oldTroop == null) {
                    mapData.getTroops().add(newTroop);
                } else {
                    ViewMapMarchTroop.delayBatchMerge(oldTroop, newTroop);
                }
            }
            if (newData.deleteMarchTroop != null && !mapData.getRemovedTroopIds().contains(newData.deleteMarchTroop)) {
                mapData.getRemovedTroopIds().add(newData.deleteMarchTroop);
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, RPCEWSyncMapData.Response> ent : userRespMap.entrySet()) {
            RequestContext.addWorldMessage(new WorldExpeditionMessage(WorldExpeditionUserManager.getInstance().getUserRead(ent.getKey()).getServerId(), ent.getValue()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, boolean createOrUpdate, ExpeditionMarchingTroop troop) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncMapDataTroopEvent " + JSON.toJSONString(watchUserIds) + "," + troop.getId());
            for (long watchUserId : watchUserIds) {
                DelayMapMarchTroop data = new DelayMapMarchTroop();
                if (createOrUpdate) {
                    data.updateMarchTroop = ExpeditionViewService.instance.createMarchingTroopView(troop);
                } else {
                    data.deleteMarchTroop = troop.getId();
                }
                data.watchUserId = watchUserId;
                orderMap.put(orderIdx.incrementAndGet(), data);
            }
        }
    }

}
