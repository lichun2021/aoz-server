package com.camelgames.doomsdayserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapDataTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapMarchTroop;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 用于合并给客户端发送消息的数量
 */
public class BatchSyncMapDataTroopEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapMarchTroop> orderMap = new ConcurrentSkipListMap<Long, DelayMapMarchTroop>();

    public BatchSyncMapDataTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCSyncMapDataTroop.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapMarchTroop newData = orderMap.get(orderId);

            RPCSyncMapDataTroop.Response resp = userRespMap.get(newData.watchUserId);
            if (resp == null) {
                resp = new RPCSyncMapDataTroop.Response();
                resp.mapData = new ViewMapData();
                resp.mapData.additive = true;
                ViewService.instance.fillResponseMessage(resp);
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
        for (Entry<Long, RPCSyncMapDataTroop.Response> ent : userRespMap.entrySet()) {
            WorldMessageManager.instance.send(ent.getKey(), ent.getValue());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(List<Long> watchUserIds, boolean createOrUpdate, MarchingTroop troop) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncMapDataTroopEvent " + JSON.toJSONString(watchUserIds) + "," + troop.getId());
            for (long watchUserId : watchUserIds) {
                DelayMapMarchTroop data = new DelayMapMarchTroop();
                if (createOrUpdate) {
                    data.updateMarchTroop = ViewService.instance.createMarchingTroopView(troop);
                } else {
                    data.deleteMarchTroop = troop.getId();
                }
                data.watchUserId = watchUserId;
                orderMap.put(orderIdx.incrementAndGet(), data);
            }
        }
    }

}
