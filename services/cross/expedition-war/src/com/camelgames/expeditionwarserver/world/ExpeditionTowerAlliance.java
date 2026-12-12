package com.camelgames.expeditionwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.ExpeditionCommonResponse;
import com.camelgames.expeditionwarserver.schedule.batch.ExpeditionBatchSyncTowerEvent;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class ExpeditionTowerAlliance {

    private final long allianceId;

    private Map<Long, Long[]> nodeTroopMap = new ConcurrentHashMap<Long, Long[]>();

    public ExpeditionTowerAlliance(long allianceId) {
        this.allianceId = allianceId;
    }

    public void addWatchingTroop(long nodeId, ExpeditionWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.getMarchType() == MarchType.reinforce) {
            return;
        }

        Set<Long> userIds = Sets.newHashSet();
        if (troopInfo.getMarchType() == MarchType.spy) {
            ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(nodeId);
            userIds.addAll(Lists.newArrayList(mapNode.getDefendTroops().values()));
        } else {
            List<Long> members = ExpeditionService.instance.findExpeditionMemberIdList(this.allianceId);
            for (long mem : members) {
                userIds.add(mem);
            }
        }

        for (long userId : userIds) {
            if (userId != troopInfo.getUserId()) {
//                ExpeditionCommonResponse.addUpdateView(userId, ExpeditionViewService.instance.createWatcherView(userId, troopInfo));
                ViewWatcher wat = ExpeditionViewService.instance.createWatcherView(userId, troopInfo);
                if(wat != null) {
                    ExpeditionBatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
            this.nodeTroopMap.put(troopInfo.getId(), new Long[] { nodeId, troopInfo.getUserId() });
        }
    }

    public void removeWatchingTroop(long troopId) {
        nodeTroopMap.remove(troopId);
        List<Long> members = ExpeditionService.instance.findExpeditionMemberIdList(this.allianceId);
        for (long mem : members) {
//            ExpeditionCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            ExpeditionBatchSyncTowerEvent.delaySync(mem, troopId);
        }
    }

    public void leaveAlliance(long userId) {
        for (long troopId : nodeTroopMap.keySet()) {
//            ExpeditionCommonResponse.addDeleteView(userId, ViewWatcher.class, troopId);
            ExpeditionBatchSyncTowerEvent.delaySync(userId, troopId);
        }
    }

    public void joinAlliance(long userId) {
        for (Entry<Long, Long[]> entry : nodeTroopMap.entrySet()) {
            long troopId = entry.getKey();
            long troopUserId = entry.getValue()[1];
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null && troopInfo.getUserId() != userId) {
                //ExpeditionCommonResponse.addUpdateView(userId, ExpeditionViewService.instance.createWatcherView(userId, troopInfo));
               ViewWatcher wat = ExpeditionViewService.instance.createWatcherView(userId, troopInfo);
               if(wat != null) {
                   ExpeditionBatchSyncTowerEvent.delaySync(userId, wat);
               }
            }
        }
    }

    public void dismissAlliance() {
        List<Long> members = ExpeditionService.instance.findExpeditionMemberIdList(this.allianceId);
        for (long mem : members) {
            for (long troopId : nodeTroopMap.keySet()) {
                ExpeditionBatchSyncTowerEvent.delaySync(mem, troopId);
//                ExpeditionCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            }
        }

        this.nodeTroopMap.clear();
    }

    public void clearNode(long nodeId) {
        List<Long> members = ExpeditionService.instance.findExpeditionMemberIdList(this.allianceId);
        List<Long> troopIds = new ArrayList<Long>(nodeTroopMap.keySet());
        for (long troopId : troopIds) {
            if (nodeTroopMap.get(troopId)[0] == nodeId) {
                nodeTroopMap.remove(troopId);
                for (long mem : members) {
                    ExpeditionBatchSyncTowerEvent.delaySync(mem, troopId);
//                    ExpeditionCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
                }
            }
        }
    }

    public Map<Long, Long[]> getTroops() {
        return Collections.unmodifiableMap(nodeTroopMap);
    }
}
