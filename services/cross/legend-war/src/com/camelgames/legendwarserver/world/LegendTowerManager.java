package com.camelgames.legendwarserver.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendOptimizeManager;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class LegendTowerManager {

    public static LegendTowerManager instance = new LegendTowerManager();
    private ConcurrentHashMap<Long, LegendTowerUser> towers = new ConcurrentHashMap<Long, LegendTowerUser>();
    private ConcurrentHashMap<Long, LegendTowerAlliance> allianceTowers = new ConcurrentHashMap<Long, LegendTowerAlliance>();

    public LegendTowerAlliance getTowerAlliance(long allianceId) {
        LegendTowerAlliance towerAlliance = this.allianceTowers.get(allianceId);
        if (towerAlliance == null) {
            synchronized (this) {
                if (towerAlliance == null) {
                    towerAlliance = new LegendTowerAlliance(allianceId);
                    this.allianceTowers.put(allianceId, towerAlliance);
                }
            }
        }
        return towerAlliance;
    }

    public LegendTowerUser getTower(long id) {
        LegendTowerUser tower = this.towers.get(id);
        if (tower == null) {
            synchronized (this) {
                if (tower == null) {
                    tower = new LegendTowerUser(id);
                    this.towers.put(id, tower);
                }
            }
        }
        return tower;
    }

    public void addRallyTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.isRallyTroop() && troopInfo.getStatus() == TroopStatus.rallying) {
            Set<Long> update = Sets.newHashSet();
            update.addAll(mapNode.getDefendTroops().values());
            update.add(mapNode.getUserId());

            notifyUpdate(troopInfo, update);
        }
    }

    public void removeRallyTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        if (troopInfo.isRallyTroop()) {
            Set<Long> delete = Sets.newHashSet();
            delete.addAll(mapNode.getDefendTroops().values());
            delete.add(mapNode.getUserId());

            notifyDelete(troopInfo, delete);
        }
    }

    public void beforeAddDefenceTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterAddDefenceTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (!LegendTroopService.instance.isWithdraw(troopInfo)) {
            LegendMapNode toNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            for (Entry<Long, Long> entry : toNode.getMarchingTroops().entrySet()) {
                LegendWarTroop temp = LegendTroopService.instance.getTroopInfo(entry.getKey());
                if (temp == null)
                    return;
                if (LegendTroopService.instance.isWithdraw(temp)) {
                    notifyDelete(temp, Sets.newHashSet(troopInfo.getUserId()));
                } else {
                    notifyUpdate(temp, troopInfo.getUserId());
                    LegendMarchingTroop marchingTroop = LegendMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(troopInfo.getId());
                    LegendOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
                }
            }
        }
    }

    public void beforeRemoveDefenceTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterRemoveDefenceTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        LegendWarNodeCity army = LegendCityNodeService.instance.getCity(troopInfo.getUserId());
        Map<Long, Long> deleteTroops = Maps.newHashMap();
        if (troopInfo.getFromNodeId() != army.getNodeId()) {
            LegendMapNode fromNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
            deleteTroops.putAll(fromNode.getMarchingTroops());
        }

        if (troopInfo.getToNodeId() != army.getNodeId()) {
            LegendMapNode toNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            deleteTroops.putAll(toNode.getMarchingTroops());
            deleteTroops.putAll(toNode.getWaitingAttackTroops());
            deleteTroops.putAll(toNode.getRallyingTroops());
        }

        notifyDelete(deleteTroops, troopInfo.getUserId());
        for (long tempId : deleteTroops.keySet()) {
            LegendMarchingTroop marchingTroop = LegendMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(tempId);
            LegendOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
        }
    }

    public void addMarchingTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        Set<Long> delete = Sets.newHashSet();
        LegendMapNode fromNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());
        notifyDelete(troopInfo, delete);

        Set<Long> update = Sets.newHashSet();
        LegendMapNode toNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (troopInfo.getMarchType() != MarchType.reinforce) {
            for (long tempId : toNode.getDefendTroops().values()) {
                if (LegendBattleService.instance.isEnemy(troopInfo.getUserId(), tempId)) {
                    update.add(tempId);
                }
            }
        }
        update.add(toNode.getUserId());
        notifyUpdate(troopInfo, update);

        if (LegendTroopService.instance.isWithdraw(troopInfo)) {
            notifyDelete(fromNode.getMarchingTroops(), troopInfo.getUserId());
            notifyDelete(fromNode.getWaitingAttackTroops(), troopInfo.getUserId());
        }
    }

    public void removeMarchingTroop(LegendMapNode mapNode, LegendWarTroop troopInfo) {
        Set<Long> delete = Sets.newHashSet();

        LegendMapNode fromNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());

        LegendMapNode toNode = LegendMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        delete.addAll(toNode.getDefendTroops().values());
        delete.add(toNode.getUserId());

        notifyDelete(troopInfo, delete);
    }

    private void notifyDelete(Map<Long, Long> troopMap, long uid) {
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER)
            return;
        LegendTowerUser tower = getTower(uid);
        for (long tid : troopMap.keySet()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(tid);
            if (troopInfo == null)
                continue;
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    private void notifyUpdate(LegendWarTroop troopInfo, long uid) {
        if (troopInfo == null)
            return;
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
            return;
        LegendTowerUser tower = getTower(uid);
        tower.addWatchingTroop(troopInfo);
    }

    private void notifyUpdate(LegendWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            notifyUpdate(troopInfo, uid);
        }
    }

    private void notifyDelete(LegendWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
                continue;
            LegendTowerUser tower = getTower(uid);
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    public void clear(long userId) {
        LegendTowerUser tower = LegendTowerManager.instance.getTower(userId);
        tower.clear();
    }

    public void processLogin(LegendUserInfo user) {
        LegendTowerUser tower = LegendTowerManager.instance.getTower(user.getId());
        Map<Long, Long> userTroopMap = new HashMap<Long, Long>(tower.getTroops());
        for (long troopId : userTroopMap.keySet()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            if (troopInfo == null) {
                tower.removeWatchingTroop(troopId);
            }
        }

        if (user.hasAlliance()) {
            LegendTowerAlliance towerAlliance = this.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (long troopId : allianceTroopMap.keySet()) {
                long troopUserId = allianceTroopMap.get(troopId)[1];
                LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
                if (troopInfo == null) {
                    towerAlliance.removeWatchingTroop(troopId);
                }
            }
        }

    }

    public List<ViewWatcher> getWatchTroops(long userId) {
        LegendUserInfo user = LegendService.instance.findLegendUser(userId);
        LegendTowerUser tower = LegendTowerManager.instance.getTower(user.getId());
        Map<Long, Long> troopMap = new HashMap<Long, Long>(tower.getTroops());
        if (user.hasAlliance()) {
            LegendTowerAlliance towerAlliance = LegendTowerManager.instance.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (Entry<Long, Long[]> entry : allianceTroopMap.entrySet()) {
                troopMap.put(entry.getKey(), entry.getValue()[1]);
            }
        }

        List<ViewWatcher> watcher = Lists.newArrayList();
        for (Entry<Long, Long> entry : troopMap.entrySet()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(entry.getKey());
            if (troopInfo != null)
                watcher.add(LegendViewService.instance.createWatcherView(user.getId(), troopInfo));
        }
        return watcher;
    }

    public List<Long> getWatchTroopsIdList(long userId) {
        List<Long> list = Lists.newArrayList();
        List<ViewWatcher> views = getWatchTroops(userId);
        for (ViewWatcher view : views) {
            list.add(view.id);
        }
        return list;
    }

}
