package com.camelgames.legendwarserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.schedule.batch.DelaySyncTower;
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
 * 延迟同步瞭望塔数据
 */
public class LegendBatchSyncTowerEvent extends LegendScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncTower> orderMap = new ConcurrentSkipListMap<Long, DelaySyncTower>();

    public LegendBatchSyncTowerEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCLWSyncAlliBattle.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelaySyncTower data = orderMap.get(orderId);

            RPCLWSyncAlliBattle.Response resp = userRespMap.get(data.watchUserId);
            if (resp == null) {
                resp = new RPCLWSyncAlliBattle.Response();
                LegendViewService.instance.fillResponseMessage(resp);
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
        for (Entry<Long, RPCLWSyncAlliBattle.Response> ent : userRespMap.entrySet()) {
            RequestContext.addWorldMessage(new WorldLegendMessage(WorldLegendUserManager.getInstance().getUserRead(ent.getKey()).getServerId(), ent.getValue()));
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
