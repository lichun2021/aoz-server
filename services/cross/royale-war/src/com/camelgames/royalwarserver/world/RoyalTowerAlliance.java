package com.camelgames.royalwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncTowerEvent;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class RoyalTowerAlliance {

    private final long allianceId;

    private Map<Long, Long[]> nodeTroopMap = new ConcurrentHashMap<Long, Long[]>();

    public RoyalTowerAlliance(long allianceId) {
        this.allianceId = allianceId;
    }

    public void addWatchingTroop(long nodeId, RoyalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.getMarchType() == MarchType.reinforce || troopInfo.getMarchType() == MarchType.attackWaterMonster || troopInfo.getMarchType() == MarchType.attackRoyalMonster) {
            return;
        }

        Set<Long> userIds = Sets.newHashSet();
        if (troopInfo.getMarchType() == MarchType.spy) {
            RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(nodeId);
            userIds.addAll(Lists.newArrayList(mapNode.getDefendTroops().values()));
        } else {
            List<Long> members = RoyalService.instance.findRoyalMemberIdList(this.allianceId);
            for (long mem : members) {
                userIds.add(mem);
            }
        }

        for (long userId : userIds) {
            if (userId != troopInfo.getUserId()) {
//                RoyalCommonResponse.addUpdateView(userId, RoyalViewService.instance.createWatcherView(userId, troopInfo));
                ViewWatcher wat = RoyalViewService.instance.createWatcherView(userId, troopInfo);
                if(wat != null) {
                    RoyalBatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
            this.nodeTroopMap.put(troopInfo.getId(), new Long[] { nodeId, troopInfo.getUserId() });
        }
    }

    public void removeWatchingTroop(long troopId) {
        nodeTroopMap.remove(troopId);
        List<Long> members = RoyalService.instance.findRoyalMemberIdList(this.allianceId);
        for (long mem : members) {
//            RoyalCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            RoyalBatchSyncTowerEvent.delaySync(mem, troopId);
        }
    }

    public void leaveAlliance(long userId) {
        for (long troopId : nodeTroopMap.keySet()) {
//            RoyalCommonResponse.addDeleteView(userId, ViewWatcher.class, troopId);
            RoyalBatchSyncTowerEvent.delaySync(userId, troopId);
        }
    }

    public void joinAlliance(long userId) {
        for (Entry<Long, Long[]> entry : nodeTroopMap.entrySet()) {
            long troopId = entry.getKey();
            long troopUserId = entry.getValue()[1];
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null && troopInfo.getUserId() != userId) {
//                RoyalCommonResponse.addUpdateView(userId, RoyalViewService.instance.createWatcherView(userId, troopInfo));
                ViewWatcher wat = RoyalViewService.instance.createWatcherView(userId, troopInfo);
                if(wat != null) {
                    RoyalBatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
        }
    }

    public void dismissAlliance() {
        List<Long> members = RoyalService.instance.findRoyalMemberIdList(this.allianceId);
        for (long mem : members) {
            for (long troopId : nodeTroopMap.keySet()) {
                RoyalBatchSyncTowerEvent.delaySync(mem, troopId);
//                RoyalCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
            }
        }

        this.nodeTroopMap.clear();
    }

    public void clearNode(long nodeId) {
        List<Long> members = RoyalService.instance.findRoyalMemberIdList(this.allianceId);
        List<Long> troopIds = new ArrayList<Long>(nodeTroopMap.keySet());
        for (long troopId : troopIds) {
            if (nodeTroopMap.get(troopId)[0] == nodeId) {
                nodeTroopMap.remove(troopId);
                for (long mem : members) {
//                    RoyalCommonResponse.addDeleteView(mem, ViewWatcher.class, troopId);
                    RoyalBatchSyncTowerEvent.delaySync(mem, troopId);
                }
            }
        }
    }

    public Map<Long, Long[]> getTroops() {
        return Collections.unmodifiableMap(nodeTroopMap);
    }
}
