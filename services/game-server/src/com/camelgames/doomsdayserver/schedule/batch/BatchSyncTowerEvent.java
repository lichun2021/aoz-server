package com.camelgames.doomsdayserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 延迟同步瞭望塔数据
 */
public class BatchSyncTowerEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncTower> orderMap = new ConcurrentSkipListMap<Long, DelaySyncTower>();

    public BatchSyncTowerEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCSync.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelaySyncTower data = orderMap.get(orderId);

            RPCSync.Response resp = userRespMap.get(data.watchUserId);
            if (resp == null) {
                resp = new RPCSync.Response();
                ViewService.instance.fillResponseMessage(resp);
                userRespMap.put(data.watchUserId, resp);
            }
            if (data.updateWatcher != null) {
                resp.commonResponse.getUpdate().add(data.updateWatcher);
            }
            if (data.deleteWatcher != null) {
                resp.commonResponse.getDelete().add(ViewWatcher.class, data.deleteWatcher);
            }
            if (data.deleteWatchers != null) {
                for (long troopId : data.deleteWatchers) {
                    resp.commonResponse.getDelete().add(ViewWatcher.class, troopId);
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

    public static void delaySync(long watcherId, Set<Long> deleteTowerTroop) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncTowerEvent delete " + watcherId + "," + JSON.toJSONString(deleteTowerTroop));
            DelaySyncTower data = new DelaySyncTower();
            data.watchUserId = watcherId;
            data.deleteWatchers = deleteTowerTroop;
            orderMap.put(orderIdx.incrementAndGet(), data);
        }
    }

}
