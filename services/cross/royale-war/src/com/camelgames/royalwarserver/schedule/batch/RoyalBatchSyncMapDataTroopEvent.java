package com.camelgames.royalwarserver.schedule.batch;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapMarchTroop;
import com.camelgames.doomsdayserver.schedule.batch.DelayMapMarchTroop;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.world.RoyalMarchingTroop;
import com.camelgames.royalwarserver.world.WorldRoyalMessage;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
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
public class RoyalBatchSyncMapDataTroopEvent extends RoyalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapMarchTroop> orderMap = new ConcurrentSkipListMap<Long, DelayMapMarchTroop>();

    public RoyalBatchSyncMapDataTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCRWSyncMapData.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapMarchTroop newData = orderMap.get(orderId);

            RPCRWSyncMapData.Response resp = userRespMap.get(newData.watchUserId);
            if (resp == null) {
                resp = new RPCRWSyncMapData.Response();
                resp.mapData = new ViewMapData();
                resp.mapData.additive = true;
                resp.userId = newData.watchUserId;
                RoyalViewService.instance.fillResponseMessage(resp);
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
        for (Entry<Long, RPCRWSyncMapData.Response> ent : userRespMap.entrySet()) {
            WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(ent.getKey());
            if (wu == null || !WorldRoyalUserManager.getInstance().joinWar(wu.getId())) {
                continue;
            }
            RequestContext.addWorldMessage(new WorldRoyalMessage(wu.getServerId(), ent.getValue()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, boolean createOrUpdate, RoyalMarchingTroop troop) {
        if (Bootstrap.isStarted() && WorldRoyalWarManager.getInstance().isDelaySync(troop.getWarId())) {
            LoggerService.debug("BatchSyncMapDataTroopEvent " + JSON.toJSONString(watchUserIds) + "," + troop.getId());
            for (long watchUserId : watchUserIds) {
                DelayMapMarchTroop data = new DelayMapMarchTroop();
                if (createOrUpdate) {
                    data.updateMarchTroop = RoyalViewService.instance.createMarchingTroopView(troop);
                } else {
                    data.deleteMarchTroop = troop.getId();
                }
                data.watchUserId = watchUserId;
                orderMap.put(orderIdx.incrementAndGet(), data);
            }
        }
    }

}
