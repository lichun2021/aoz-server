package com.camelgames.survialwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncTowerEvent;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class SurvivalTowerAlliance {

    private final long allianceId;

    private Map<Long, Long[]> nodeTroopMap = new ConcurrentHashMap<Long, Long[]>();

    public SurvivalTowerAlliance(long allianceId) {
        this.allianceId = allianceId;
    }

    public void addWatchingTroop(long nodeId, SurvivalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.getMarchType() == MarchType.reinforce || troopInfo.getMarchType() == MarchType.attackWaterMonster) {
            return;
        }

        Set<Long> userIds = Sets.newHashSet();
        if (troopInfo.getMarchType() == MarchType.spy) {
            SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(nodeId);
            userIds.addAll(Lists.newArrayList(mapNode.getDefendTroops().values()));
        } else {
            List<Long> members = SurvivalService.instance.findSurvivalMemberIdList(this.allianceId);
            for (long mem : members) {
                userIds.add(mem);
            }
        }

        for (long userId : userIds) {
            if (userId != troopInfo.getUserId()) {
//                SurvivalCommonResponse.addUpdateView(userId, SurvivalViewService.instance.createWatcherView(userId, troopInfo));
                ViewWatcher wat = SurvivalViewService.instance.createWatcherView(userId, troopInfo);
                if(wat != null) {
                    SurvivalBatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
            this.nodeTroopMap.put(troopInfo.getId(), new Long[] { nodeId, troopInfo.getUserId() });
        }
    }

    public void removeWatchingTroop(long troopId) {
        nodeTroopMap.remove(troopId);
        List<Long> members = SurvivalService.instance.findSurvivalMemberIdList(this.allianceId);
        for (long mem : members) {
//            SurvivalCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            SurvivalBatchSyncTowerEvent.delaySync(mem, troopId);
        }
    }

    public void leaveAlliance(long userId) {
        for (long troopId : nodeTroopMap.keySet()) {
//            SurvivalCommonResponse.addDeleteView(userId, ViewWatcher.class, troopId);
            SurvivalBatchSyncTowerEvent.delaySync(userId, troopId);
        }
    }

    public void joinAlliance(long userId) {
        for (Entry<Long, Long[]> entry : nodeTroopMap.entrySet()) {
            long troopId = entry.getKey();
            long troopUserId = entry.getValue()[1];
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null && troopInfo.getUserId() != userId) {
//                SurvivalCommonResponse.addUpdateView(userId, SurvivalViewService.instance.createWatcherView(userId, troopInfo));
                ViewWatcher wat = SurvivalViewService.instance.createWatcherView(userId, troopInfo);
                if(wat != null) {
                    SurvivalBatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
        }
    }

    public void dismissAlliance() {
        List<Long> members = SurvivalService.instance.findSurvivalMemberIdList(this.allianceId);
        for (long mem : members) {
            for (long troopId : nodeTroopMap.keySet()) {
                SurvivalBatchSyncTowerEvent.delaySync(mem, troopId);
//                SurvivalCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            }
        }

        this.nodeTroopMap.clear();
    }

    public void clearNode(long nodeId) {
        List<Long> members = SurvivalService.instance.findSurvivalMemberIdList(this.allianceId);
        List<Long> troopIds = new ArrayList<Long>(nodeTroopMap.keySet());
        for (long troopId : troopIds) {
            if (nodeTroopMap.get(troopId)[0] == nodeId) {
                nodeTroopMap.remove(troopId);
                for (long mem : members) {
//                    SurvivalCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
                    SurvivalBatchSyncTowerEvent.delaySync(mem, troopId);
                }
            }
        }
    }

    public Map<Long, Long[]> getTroops() {
        return Collections.unmodifiableMap(nodeTroopMap);
    }
}
