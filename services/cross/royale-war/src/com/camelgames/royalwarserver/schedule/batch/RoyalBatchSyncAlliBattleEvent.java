package com.camelgames.royalwarserver.schedule.batch;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.schedule.batch.DelaySyncAlliBattle;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalViewService;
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
 * 延迟同步联盟战争数据
 */
public class RoyalBatchSyncAlliBattleEvent extends RoyalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncAlliBattle> orderMap = new ConcurrentSkipListMap<Long, DelaySyncAlliBattle>();

    public RoyalBatchSyncAlliBattleEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCEWSyncAlliBattle.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelaySyncAlliBattle data = orderMap.get(orderId);

            RPCEWSyncAlliBattle.Response resp = userRespMap.get(data.watchUserId);
            if (resp == null) {
                resp = new RPCEWSyncAlliBattle.Response();
                RoyalViewService.instance.fillResponseMessage(resp);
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
        for (Entry<Long, RPCEWSyncAlliBattle.Response> ent : userRespMap.entrySet()) {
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

    public static void delaySync(Collection<Long> watcherIds, List<ViewAllianceBattleTroop> createTroops, List<ViewAllianceBattleTroop> updateTroops, List<Long> deleteTroops, long warId) {
        if (Bootstrap.isStarted() && WorldRoyalWarManager.getInstance().isDelaySync(warId)) {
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
