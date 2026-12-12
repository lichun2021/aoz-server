package com.camelgames.survialwarserver.schedule.batch;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWAllianceInBattle;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class SurvivalBatchSyncAllianceInBattleEvent extends SurvivalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentHashMap<Long, Map<Long, Boolean>> orderMap = new ConcurrentHashMap<>();

    public SurvivalBatchSyncAllianceInBattleEvent() {
        super(0);
    }


    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);
        Map<Long, Boolean> data = new HashMap<>();
        for (long orderId : orderIdxs) {
            Map<Long, Boolean> newData = orderMap.get(orderId);
            data.putAll(newData);
            orderMap.remove(orderId);
        }
        for (Entry<Long, Boolean> entry : data.entrySet()) {
            WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(entry.getKey());
            if (alliance != null) {
                RPCSWAllianceInBattle.Response resp = new RPCSWAllianceInBattle.Response();
                resp.allianceId = entry.getKey();
                resp.inBattle = entry.getValue();
                resp.success = true;
                RequestContext.addWorldMessage(new WorldSurvivalMessage(alliance.getServerId(), resp));
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(long allianceId, boolean inBattle) {
        if (Bootstrap.isStarted()) {
            Map<Long, Boolean> data = new HashMap<>();
            data.put(allianceId, inBattle);
            orderMap.put(orderIdx.incrementAndGet(), data);
        }
    }
}
