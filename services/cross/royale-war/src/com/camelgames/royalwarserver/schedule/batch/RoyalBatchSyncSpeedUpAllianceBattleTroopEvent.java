package com.camelgames.royalwarserver.schedule.batch;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.world.WorldRoyalMessage;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RoyalBatchSyncSpeedUpAllianceBattleTroopEvent extends RoyalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, ViewUpdateSpeedUpAllianceBattleTroop> orderMap = new ConcurrentSkipListMap<Long, ViewUpdateSpeedUpAllianceBattleTroop>();

    public RoyalBatchSyncSpeedUpAllianceBattleTroopEvent() {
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
                    RoyalViewService.instance.fillResponseMessage(resp);
                    userRespMap.put(view.watchUserId, resp);
                }
            } else {
                resp = alliRespMap.get(view.watchAlliId);
                if (resp == null) {
                    resp = new RPCBatchUpdateSpeedUpAllianceBattleTroop.Response();
                    RoyalViewService.instance.fillResponseMessage(resp);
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
            if (resp.users == null) {
                resp.users = Lists.newArrayList();
            }
            if (!resp.users.contains(view.watchUserId)) {
                resp.users.add(view.watchUserId);
            }
            orderMap.remove(orderId);
        }

        for (RPCBatchUpdateSpeedUpAllianceBattleTroop.Response msg : alliRespMap.values()) {
            RequestContext.addWorldMessage(new WorldRoyalMessage(WorldRoyalUserManager.getInstance().getUserRead(msg.users.get(0)).getServerId(), msg));
        }
        for (RPCBatchUpdateSpeedUpAllianceBattleTroop.Response msg : userRespMap.values()) {
            RequestContext.addWorldMessage(new WorldRoyalMessage(WorldRoyalUserManager.getInstance().getUserRead(msg.users.get(0)).getServerId(), msg));
        }
    }

    public static void delaySync(Collection<Long> watchUserIds, RoyalWarTroop troopInfo) {
        if (Bootstrap.isStarted() && WorldRoyalWarManager.getInstance().isDelaySync(troopInfo.getWarId())) {
            LoggerService.debug("BatchUpdateSpeedUpAllianceBattleTroopEvent " + JSON.toJSONString(watchUserIds) + "," + troopInfo.getId());
            for (long watchUserId : watchUserIds) {
                if (watchUserId == UserInfo.NO_USER || watchUserId == UserInfo.ADMIN_USER || watchUserId == UserInfo.NPC_USER)
                    continue;
                ViewUpdateSpeedUpAllianceBattleTroop view = new ViewUpdateSpeedUpAllianceBattleTroop();
                view.id = troopInfo.getId();
                view.timeleft = troopInfo.getTimeLeft() / 1000;
                view.totalTime = troopInfo.getTotalTime() / 1000;
                view.arriveTime = troopInfo.getEndMarchTime();
                view.watchUserId = watchUserId;
//                view.watchAlliId = WorldRoyalUserManager.getInstance().getAllianceId(watchUserId);
                orderMap.put(orderIdx.incrementAndGet(), view);
            }
        }
    }

}
