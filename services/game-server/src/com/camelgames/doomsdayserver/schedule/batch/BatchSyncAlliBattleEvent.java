package com.camelgames.doomsdayserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 延迟同步联盟战争数据
 */
public class BatchSyncAlliBattleEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncAlliBattle> orderMap = new ConcurrentSkipListMap<Long, DelaySyncAlliBattle>();

    public BatchSyncAlliBattleEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCSync.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelaySyncAlliBattle data = orderMap.get(orderId);

            RPCSync.Response resp = userRespMap.get(data.watchUserId);
            if (resp == null) {
                resp = new RPCSync.Response();
                ViewService.instance.fillResponseMessage(resp);
                userRespMap.put(data.watchUserId, resp);
            }
            if (data.createTroops != null) {
                for (ViewAllianceBattleTroop trp : data.createTroops) {
                    resp.commonResponse.getCreate().add(trp);
                }
            }
            if (data.updateTroops != null) {
                for (ViewAllianceBattleTroop trp : data.updateTroops) {
                    resp.commonResponse.getUpdate().add(trp);
                }
            }
            if (data.deleteTroops != null) {
                for (long trp : data.deleteTroops) {
                    resp.commonResponse.getDelete().add(ViewAllianceBattleTroop.class, trp);
                }
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, RPCSync.Response> ent : userRespMap.entrySet()) {
            WorldMessageManager.instance.send(ent.getKey(), ent.getValue());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(List<Long> watcherIds, List<ViewAllianceBattleTroop> createTroops, List<ViewAllianceBattleTroop> updateTroops, List<Long> deleteTroops) {
        if (Bootstrap.isStarted()) {
            if (createTroops.isEmpty() && updateTroops.isEmpty() && deleteTroops.isEmpty()) {
                return;
            }
            LoggerService.debug("BatchSyncAlliBattleEvent " + JSON.toJSONString(watcherIds) + " delete " + JSON.toJSONString(deleteTroops));
            for (long watcherId : watcherIds) {
                DelaySyncAlliBattle data = new DelaySyncAlliBattle();
                data.watchUserId = watcherId;
                data.createTroops = createTroops;
                data.updateTroops = updateTroops;
                data.deleteTroops = deleteTroops;
                orderMap.put(orderIdx.incrementAndGet(), data);
            }
        }
    }

}
