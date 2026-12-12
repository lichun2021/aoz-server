package com.camelgames.survialwarserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.schedule.batch.DelaySyncTower;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 延迟同步瞭望塔数据
 */
public class SurvivalBatchSyncTowerEvent extends SurvivalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelaySyncTower> orderMap = new ConcurrentSkipListMap<Long, DelaySyncTower>();

    public SurvivalBatchSyncTowerEvent() {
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
                SurvivalViewService.instance.fillResponseMessage(resp);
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
            WorldSurvivalUser wu = WorldSurvivalUserManager.getInstance().getUserRead(ent.getKey());
            if (wu == null || !WorldSurvivalUserManager.getInstance().joinWar(wu.getId())) {
                continue;
            }
            RequestContext.addWorldMessage(new WorldSurvivalMessage(wu.getServerId(), ent.getValue()));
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
