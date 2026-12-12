package com.camelgames.legendwarserver.schedule.batch;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.schedule.batch.DelaySyncAlliBattle;
import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.schedule.LegendScheduleEvent;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.world.WorldLegendMessage;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 延迟同步联盟战争数据
 */
public class LegendBatchSyncAlliBattleEvent extends LegendScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncAlliBattle> orderMap = new ConcurrentSkipListMap<Long, DelaySyncAlliBattle>();

    public LegendBatchSyncAlliBattleEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCLWSyncAlliBattle.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelaySyncAlliBattle data = orderMap.get(orderId);

            RPCLWSyncAlliBattle.Response resp = userRespMap.get(data.watchUserId);
            if (resp == null) {
                resp = new RPCLWSyncAlliBattle.Response();
                LegendViewService.instance.fillResponseMessage(resp);
                resp.userId = data.watchUserId;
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
        for (Entry<Long, RPCLWSyncAlliBattle.Response> ent : userRespMap.entrySet()) {
            RequestContext.addWorldMessage(new WorldLegendMessage(WorldLegendUserManager.getInstance().getUserRead(ent.getKey()).getServerId(), ent.getValue()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watcherIds, List<ViewAllianceBattleTroop> createTroops, List<ViewAllianceBattleTroop> updateTroops, List<Long> deleteTroops) {
        if (Bootstrap.isStarted()) {
            if (createTroops.isEmpty() && updateTroops.isEmpty() && deleteTroops.isEmpty()) {
                return;
            }
            LoggerService.debug("BatchSyncAlliBattleEvent " + JSON.toJSONString(watcherIds));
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
