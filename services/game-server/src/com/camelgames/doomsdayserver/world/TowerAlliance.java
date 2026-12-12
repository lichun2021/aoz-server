package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncTowerEvent;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class TowerAlliance {

    private final long allianceId;

    private Map<Long, Long[]> nodeTroopMap = new ConcurrentHashMap<Long, Long[]>();

    public TowerAlliance(long allianceId) {
        this.allianceId = allianceId;
    }

    public void addWatchingTroop(long nodeId, TroopInfo troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.getMarchType() == MarchType.reinforce || troopInfo.getMarchType() == MarchType.crownMarch || troopInfo.getMarchType() == MarchType.attackAllianceNpc || troopInfo
                .getMarchType() == MarchType.attackWaterMonster || troopInfo.getMarchType() == MarchType.visitNpc || troopInfo.getMarchType() == MarchType.challengeNpc4 || troopInfo
                        .getMarchType() == MarchType.attackNpc6 || troopInfo.getMarchType() == MarchType.remKill || troopInfo.getMarchType() == MarchType.attackSummonMonster || troopInfo
                                .getMarchType() == MarchType.attackPveChapter) {
            return;
        }

        Set<Long> userIds = Sets.newHashSet();
        if (troopInfo.getMarchType() == MarchType.spy) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            userIds.addAll(Lists.newArrayList(mapNode.getDefendTroops().values()));
        } else {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(this.allianceId);
            for (AllianceMember mem : members) {
                userIds.add(mem.getUserId());
            }
        }

        for (long userId : userIds) {
            if (userId != troopInfo.getUserId()) {
                ViewWatcher wat = ViewService.instance.createWatcherView(userId, troopInfo);
                if (wat != null) {
                    BatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
            this.nodeTroopMap.put(troopInfo.getId(), new Long[] { nodeId, troopInfo.getUserId() });
        }
    }

    public void removeWatchingTroop(long troopId) {
        nodeTroopMap.remove(troopId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(this.allianceId);
        for (AllianceMember mem : members) {
            BatchSyncTowerEvent.delaySync(mem.getUserId(), troopId);
        }
    }

    public void leaveAlliance(long userId) {
        for (long troopId : nodeTroopMap.keySet())
            BatchSyncTowerEvent.delaySync(userId, troopId);
    }

    public void joinAlliance(long userId) {
        for (Entry<Long, Long[]> entry : nodeTroopMap.entrySet()) {
            long troopId = entry.getKey();
            long troopUserId = entry.getValue()[1];
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUserId, troopId);
            if (troopInfo != null && troopInfo.getUserId() != userId) {
                ViewWatcher wat = ViewService.instance.createWatcherView(userId, troopInfo);
                if (wat != null) {
                    BatchSyncTowerEvent.delaySync(userId, wat);
                }
            }
        }
    }

    public void dismissAlliance() {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(this.allianceId);
        for (AllianceMember mem : members) {
            for (long troopId : nodeTroopMap.keySet()) {
                BatchSyncTowerEvent.delaySync(mem.getUserId(), troopId);
            }
        }

        this.nodeTroopMap.clear();
    }

    public void clearNode(long nodeId) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(this.allianceId);
        List<Long> troopIds = new ArrayList<Long>(nodeTroopMap.keySet());
        for (long troopId : troopIds) {
            if (nodeTroopMap.get(troopId)[0] == nodeId) {
                nodeTroopMap.remove(troopId);
                for (AllianceMember mem : members) {
                    BatchSyncTowerEvent.delaySync(mem.getUserId(), troopId);
                }
            }
        }
    }

    public Map<Long, Long[]> getTroops() {
        return Collections.unmodifiableMap(nodeTroopMap);
    }
}
