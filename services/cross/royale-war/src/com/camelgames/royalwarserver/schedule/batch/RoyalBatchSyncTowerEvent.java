package com.camelgames.royalwarserver.schedule.batch;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.schedule.batch.DelaySyncTower;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.world.WorldRoyalMessage;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 延迟同步瞭望塔数据
 */
public class RoyalBatchSyncTowerEvent extends RoyalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncTower> orderMap = new ConcurrentSkipListMap<Long, DelaySyncTower>();

    public RoyalBatchSyncTowerEvent() {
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
                RoyalViewService.instance.fillResponseMessage(resp);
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
