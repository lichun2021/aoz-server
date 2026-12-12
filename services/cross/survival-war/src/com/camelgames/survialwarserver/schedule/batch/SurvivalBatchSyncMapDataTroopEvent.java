package com.camelgames.survialwarserver.schedule.batch;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapMarchTroop;
import com.camelgames.doomsdayserver.schedule.batch.DelayMapMarchTroop;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroop;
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
public class SurvivalBatchSyncMapDataTroopEvent extends SurvivalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapMarchTroop> orderMap = new ConcurrentSkipListMap<Long, DelayMapMarchTroop>();

    public SurvivalBatchSyncMapDataTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapMarchTroop newData = orderMap.get(orderId);

            RPCSWSyncMapData.Response resp = userRespMap.get(newData.watchUserId);
            if (resp == null) {
                resp = new RPCSWSyncMapData.Response();
                resp.mapData = new ViewSWMapData();
                resp.userId = newData.watchUserId;
                SurvivalViewService.instance.fillResponseMessage(resp);
                userRespMap.put(newData.watchUserId, resp);
            }
            ViewSWMapData mapData = resp.mapData;
            ViewSWMapMarchTroop newTroop = newData.updateSWMarchTroop;
            if (newTroop != null) {
                ViewSWMapMarchTroop oldTroop = null;
                for (ViewSWMapMarchTroop troop : mapData.getTroops()) {
                    if (troop.id == newTroop.id) {
                        oldTroop = troop;
                    }
                }
                if (oldTroop == null) {
                    mapData.getTroops().add(newTroop);
                } else {
                    ViewSWMapMarchTroop.delayBatchMerge(oldTroop, newTroop);
                }
            }
            if (newData.deleteMarchTroop != null && !mapData.getRemovedTroopIds().contains(newData.deleteMarchTroop)) {
                mapData.getRemovedTroopIds().add(newData.deleteMarchTroop);
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, Response> ent : userRespMap.entrySet()) {
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(ent.getKey());
            if (user.getViewportNodeId() != -1) {
                RequestContext.addWorldMessage(new WorldSurvivalMessage(user.getServerId(), ent.getValue()));
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, boolean createOrUpdate, SurvivalMarchingTroop troop) {
        if (Bootstrap.isStarted() && WorldSurvivalWarManager.getInstance().isDelaySync(troop.getWarId())) {
            for (long watchUserId : watchUserIds) {
                DelayMapMarchTroop data = new DelayMapMarchTroop();
                if (createOrUpdate) {
                    data.updateSWMarchTroop = SurvivalViewService.instance.createMarchingTroopView(troop);
                } else {
                    data.deleteMarchTroop = troop.getId();
                }
                data.watchUserId = watchUserId;
                orderMap.put(orderIdx.incrementAndGet(), data);
            }
        }
    }

}
