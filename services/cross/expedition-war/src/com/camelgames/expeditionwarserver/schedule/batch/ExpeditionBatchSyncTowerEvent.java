package com.camelgames.expeditionwarserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEvent;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.schedule.batch.DelaySyncTower;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 延迟同步瞭望塔数据
 */
public class ExpeditionBatchSyncTowerEvent extends ExpeditionScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncTower> orderMap = new ConcurrentSkipListMap<Long, DelaySyncTower>();

    public ExpeditionBatchSyncTowerEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCEWSyncAlliBattle.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelaySyncTower data = orderMap.get(orderId);

            RPCEWSyncAlliBattle.Response resp = userRespMap.get(data.watchUserId);
            if (resp == null) {
                resp = new RPCEWSyncAlliBattle.Response();
                ExpeditionViewService.instance.fillResponseMessage(resp);
                resp.userId = data.watchUserId;
                userRespMap.put(data.watchUserId, resp);
            }
            if (data.updateWatcher != null) {
                resp.commonResponse.getUpdate().add(data.updateWatcher);
            }
            if (data.deleteWatcher != null) {
                resp.commonResponse.getDelete().add(ViewWatcher.class, data.deleteWatcher);
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, RPCEWSyncAlliBattle.Response> ent : userRespMap.entrySet()) {
            RequestContext.addWorldMessage(new WorldExpeditionMessage(WorldExpeditionUserManager.getInstance().getUserRead(ent.getKey()).getServerId(), ent.getValue()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(long watcherId, ViewWatcher updateTowerTroop) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncTowerEvent update " + watcherId + "," + updateTowerTroop.id);
            DelaySyncTower data = new DelaySyncTower();
            data.watchUserId = watcherId;
            data.updateWatcher = updateTowerTroop;
            orderMap.put(orderIdx.incrementAndGet(), data);
        }
    }

    public static void delaySync(long watcherId, long deleteTowerTroop) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncTowerEvent delete " + watcherId + "," + deleteTowerTroop);
            DelaySyncTower data = new DelaySyncTower();
            data.watchUserId = watcherId;
            data.deleteWatcher = deleteTowerTroop;
            orderMap.put(orderIdx.incrementAndGet(), data);
        }
    }

}
