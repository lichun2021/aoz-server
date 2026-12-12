package com.camelgames.royalwarserver.schedule.batch;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatchAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBatchAddMarchingTroop;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.world.RoyalMapNode;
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
 * 用于合并给客户端发送消息的数量
 */
public class RoyalBatchSyncAddMarchingTroopEvent extends RoyalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop> orderMap = new ConcurrentSkipListMap<Long, ViewBatchAddMarchingTroop>();

    public RoyalBatchSyncAddMarchingTroopEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> oderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(oderIdxs);

        Map<Long, RPCBatchAddMarchingTroop.Response> userRespMap = Maps.newHashMap();// 没有联盟的根据watchUserId合并
        for (long orderId : oderIdxs) {
            ViewBatchAddMarchingTroop newTroop = orderMap.get(orderId);

            RPCBatchAddMarchingTroop.Response resp = null;
            resp = userRespMap.get(newTroop.watchUserId);
            if (resp == null) {
                resp = new RPCBatchAddMarchingTroop.Response();
                resp.userId = newTroop.watchUserId;
                RoyalViewService.instance.fillResponseMessage(resp);
                userRespMap.put(newTroop.watchUserId, resp);
            }
            ViewBatchAddMarchingTroop oldTroop = null;
            for (ViewBatchAddMarchingTroop temp : resp.datas) {
                if (temp.battleId == newTroop.battleId && temp.troopId == newTroop.troopId) {
                    oldTroop = temp;
                    break;
                }
            }
            if (oldTroop == null) {
                resp.datas.add(newTroop);
            } else {
                if (newTroop.marchingTroop.speedupData) {
                    oldTroop.marchingTroop.arriveFrame = newTroop.marchingTroop.arriveFrame;
                } else {
                    resp.datas.remove(oldTroop);
                    resp.datas.add(newTroop);
                }
            }
            orderMap.remove(orderId);
        }

        for (Entry<Long, RPCBatchAddMarchingTroop.Response> ent : userRespMap.entrySet()) {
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

    public static void delaySync(Collection<Long> watchUserIds, BattleTroopData troopData, RoyalMapNode mapNode) {
        if (Bootstrap.isStarted() && WorldRoyalWarManager.getInstance().isDelaySync(mapNode.getWarId())) {
            LoggerService.debug("BatchSyncAddMarchingTroopEvent " + JSON.toJSONString(watchUserIds) + "," + mapNode.getBattleId());
            for (long watchUserId : watchUserIds) {
                ViewBatchAddMarchingTroop view = new ViewBatchAddMarchingTroop();
                view.watchUserId = watchUserId;
                view.marchingTroop = troopData;
                view.troopId = troopData.troopId;
                view.battleId = mapNode.getBattleId();
                orderMap.put(orderIdx.incrementAndGet(), view);
            }
        }
    }

}
