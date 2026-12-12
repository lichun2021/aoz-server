package com.camelgames.survialwarserver.schedule.batch;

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
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 延迟同步联盟战争数据
 */
public class SurvivalBatchSyncAlliBattleEvent extends SurvivalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncAlliBattle> orderMap = new ConcurrentSkipListMap<Long, DelaySyncAlliBattle>();

    public SurvivalBatchSyncAlliBattleEvent() {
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
                SurvivalViewService.instance.fillResponseMessage(resp);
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
            RequestContext.addWorldMessage(new WorldSurvivalMessage(WorldSurvivalUserManager.getInstance().getUserRead(ent.getKey()).getServerId(), ent.getValue()));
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
