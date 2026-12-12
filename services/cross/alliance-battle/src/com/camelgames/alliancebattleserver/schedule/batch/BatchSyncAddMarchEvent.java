package com.camelgames.alliancebattleserver.schedule.batch;

import com.camelgames.alliancebattleserver.schedule.ScheduleEvent;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

public class BatchSyncAddMarchEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, ViewAlliBattleUpdataData> orderMap = new ConcurrentSkipListMap<Long, ViewAlliBattleUpdataData>();

    public BatchSyncAddMarchEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCUpdateAlliBattle.Response> respMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            ViewAlliBattleUpdataData newTroop = orderMap.get(orderId);

            RPCUpdateAlliBattle.Response resp = respMap.get(newTroop.batchSyncWarId);
            if (resp == null) {
                resp = new RPCUpdateAlliBattle.Response();
                resp.success = true;
                resp.sid = 0;
                resp.updateDataList = Lists.newArrayList();
                respMap.put(newTroop.batchSyncWarId, resp);
            }
            ViewAlliBattleUpdataData oldTroop = null;
            for (ViewAlliBattleUpdataData temp : resp.updateDataList) {
                if (temp.id.longValue() == newTroop.id.longValue()) {
                    oldTroop = temp;
                    break;
                }
            }
            if (oldTroop == null) {
                resp.updateDataList.add(newTroop);
            } else {
                oldTroop.endMarchTime = newTroop.endMarchTime;
                oldTroop.fromNode = newTroop.fromNode;
                oldTroop.toNode = newTroop.toNode;
                oldTroop.id = newTroop.id;
                oldTroop.user = newTroop.user;
                oldTroop.soldiers = newTroop.soldiers;
                oldTroop.timeLeft = newTroop.timeLeft;
                oldTroop.totalTime = newTroop.totalTime;
                oldTroop.withdraw = newTroop.withdraw;
                oldTroop.replayMarchUserId = newTroop.replayMarchUserId;
            }
            if (resp.users == null) {
                resp.users = Lists.newArrayList();
            }
            for (long uid : newTroop.batchSyncUserIds) {
                if (resp.users.contains(uid))
                    continue;
                resp.users.add(uid);
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, RPCUpdateAlliBattle.Response> ent : respMap.entrySet()) {
            RPCUpdateAlliBattle.Response response = ent.getValue();
            // updateData一定要有数据,有很多地方都是直接引用这个字段
            if (response.updateData == null && response.updateDataList.size() > 0) {
                response.updateData = response.updateDataList.get(0);
                response.updateDataList.remove(0);
            }
            WorldMessage message = new WorldMessage(response, ent.getKey());
            message.setWatchers(ent.getValue().users);
            WorldMessageManager.instance.send(message);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(long warId, ViewAlliBattleUpdataData data) {
        data.batchSyncWarId = warId;
        data.batchSyncUserIds = Lists.newArrayList(WorldAllianceWarManager.instance.findWatchersInWar(warId));
        orderMap.put(orderIdx.incrementAndGet(), data);
    }

}
