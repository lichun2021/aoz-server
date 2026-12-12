package com.camelgames.doomsdayserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 用于合并给客户端发送消息的数量
 */
public class BatchSyncSpeedUpAllianceBattleTroopEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, ViewUpdateSpeedUpAllianceBattleTroop> orderMap = new ConcurrentSkipListMap<Long, ViewUpdateSpeedUpAllianceBattleTroop>();

    public BatchSyncSpeedUpAllianceBattleTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> oderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(oderIdxs);

        Map<Long, RPCBatchUpdateSpeedUpAllianceBattleTroop.Response> alliRespMap = Maps.newHashMap(); // 有联盟的根据watchAlliId消息合并
        Map<Long, RPCBatchUpdateSpeedUpAllianceBattleTroop.Response> userRespMap = Maps.newHashMap();// 没有联盟的根据watchUserId合并

        for (long orderId : oderIdxs) {
            ViewUpdateSpeedUpAllianceBattleTroop view = orderMap.get(orderId);

            RPCBatchUpdateSpeedUpAllianceBattleTroop.Response resp = null;
            if (view.watchAlliId == 0) {
                resp = userRespMap.get(view.watchUserId);
                if (resp == null) {
                    resp = new RPCBatchUpdateSpeedUpAllianceBattleTroop.Response();
                    ViewService.instance.fillResponseMessage(resp);
                    userRespMap.put(view.watchUserId, resp);
                }
            } else {
                resp = alliRespMap.get(view.watchAlliId);
                if (resp == null) {
                    resp = new RPCBatchUpdateSpeedUpAllianceBattleTroop.Response();
                    ViewService.instance.fillResponseMessage(resp);
                    alliRespMap.put(view.watchAlliId, resp);
                }
            }
            boolean exists = false;
            for (ViewUpdateSpeedUpAllianceBattleTroop temp : resp.datas) {
                if (temp.id - view.id == 0) {
                    exists = true;
                    temp.timeleft = view.timeleft;
                    temp.totalTime = view.totalTime;
                    temp.arriveTime = view.arriveTime;
                }
            }
            if (!exists) {
                resp.datas.add(view);
            }
            resp.batchUpdateUserIds.add(view.watchUserId);
            orderMap.remove(orderId);
        }

        for (RPCBatchUpdateSpeedUpAllianceBattleTroop.Response msg : alliRespMap.values()) {
            WorldMessageManager.instance.send(msg.batchUpdateUserIds, msg);
        }
        for (RPCBatchUpdateSpeedUpAllianceBattleTroop.Response msg : userRespMap.values()) {
            WorldMessageManager.instance.send(msg.batchUpdateUserIds, msg);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(List<Long> watchUserIds, TroopInfo troopInfo) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchUpdateSpeedUpAllianceBattleTroopEvent " + JSON.toJSONString(watchUserIds) + "," + troopInfo.getId());
            for (long watchUserId : watchUserIds) {
                ViewUpdateSpeedUpAllianceBattleTroop view = new ViewUpdateSpeedUpAllianceBattleTroop();
                view.id = troopInfo.getId();
                view.timeleft = troopInfo.getTimeLeft() / 1000;
                view.totalTime = troopInfo.getTotalTime() / 1000;
                view.arriveTime = troopInfo.getEndMarchTime();
                view.watchUserId = watchUserId;
                view.watchAlliId = WorldUserManager.getInstance().getAllianceId(watchUserId);
                orderMap.put(orderIdx.incrementAndGet(), view);
            }
        }
    }

}
