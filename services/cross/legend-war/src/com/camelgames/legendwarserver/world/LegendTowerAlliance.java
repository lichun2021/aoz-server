package com.camelgames.legendwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.LegendCommonResponse;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncTowerEvent;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class LegendTowerAlliance {

    private final long allianceId;

    private Map<Long, Long[]> nodeTroopMap = new ConcurrentHashMap<Long, Long[]>();

    public LegendTowerAlliance(long allianceId) {
        this.allianceId = allianceId;
    }

    public void addWatchingTroop(long nodeId, LegendWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.getMarchType() == MarchType.reinforce || troopInfo.getMarchType() == MarchType.attackWaterMonster || troopInfo.getMarchType() == MarchType.attackLegendMonster) {
            return;
        }

        Set<Long> userIds = Sets.newHashSet();
        if (troopInfo.getMarchType() == MarchType.spy) {
            LegendMapNode mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(nodeId);
            userIds.addAll(Lists.newArrayList(mapNode.getDefendTroops().values()));
        } else {
            List<Long> members = LegendService.instance.findLegendMemberIdList(this.allianceId);
            for (long mem : members) {
                userIds.add(mem);
            }
        }

        for (long userId : userIds) {
            if (userId != troopInfo.getUserId()) {
//                LegendCommonResponse.addUpdateView(userId, LegendViewService.instance.createWatcherView(userId, troopInfo));
                ViewWatcher wat = LegendViewService.instance.createWatcherView(userId, troopInfo);
                if(wat != null) {
                    LegendBatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
            this.nodeTroopMap.put(troopInfo.getId(), new Long[] { nodeId, troopInfo.getUserId() });
        }
    }

    public void removeWatchingTroop(long troopId) {
        nodeTroopMap.remove(troopId);
        List<Long> members = LegendService.instance.findLegendMemberIdList(this.allianceId);
        for (long mem : members) {
//            LegendCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            LegendBatchSyncTowerEvent.delaySync(mem, troopId);
        }
    }

    public void leaveAlliance(long userId) {
        for (long troopId : nodeTroopMap.keySet()) {
//            LegendCommonResponse.addDeleteView(userId, ViewWatcher.class, troopId);
            LegendBatchSyncTowerEvent.delaySync(userId, troopId);
        }
    }

    public void joinAlliance(long userId) {
        for (Entry<Long, Long[]> entry : nodeTroopMap.entrySet()) {
            long troopId = entry.getKey();
            long troopUserId = entry.getValue()[1];
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null && troopInfo.getUserId() != userId) {
//                LegendCommonResponse.addUpdateView(userId, LegendViewService.instance.createWatcherView(userId, troopInfo));
                ViewWatcher wat = LegendViewService.instance.createWatcherView(userId, troopInfo);
                if(wat != null) {
                    LegendBatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
        }
    }

    public void dismissAlliance() {
        List<Long> members = LegendService.instance.findLegendMemberIdList(this.allianceId);
        for (long mem : members) {
            for (long troopId : nodeTroopMap.keySet()) {
                LegendBatchSyncTowerEvent.delaySync(mem, troopId);
//                LegendCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            }
        }

        this.nodeTroopMap.clear();
    }

    public void clearNode(long nodeId) {
        List<Long> members = LegendService.instance.findLegendMemberIdList(this.allianceId);
        List<Long> troopIds = new ArrayList<Long>(nodeTroopMap.keySet());
        for (long troopId : troopIds) {
            if (nodeTroopMap.get(troopId)[0] == nodeId) {
                nodeTroopMap.remove(troopId);
                for (long mem : members) {
//                    LegendCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
                    LegendBatchSyncTowerEvent.delaySync(mem, troopId);
                }
            }
        }
    }

    public Map<Long, Long[]> getTroops() {
        return Collections.unmodifiableMap(nodeTroopMap);
    }
}
