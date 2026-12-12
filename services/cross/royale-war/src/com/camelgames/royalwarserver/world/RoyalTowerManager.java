package com.camelgames.royalwarserver.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalOptimizeManager;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class RoyalTowerManager {

    public static RoyalTowerManager instance = new RoyalTowerManager();
    private ConcurrentHashMap<Long, RoyalTowerUser> towers = new ConcurrentHashMap<Long, RoyalTowerUser>();
    private ConcurrentHashMap<Long, RoyalTowerAlliance> allianceTowers = new ConcurrentHashMap<Long, RoyalTowerAlliance>();

    public RoyalTowerAlliance getTowerAlliance(long allianceId) {
        RoyalTowerAlliance towerAlliance = this.allianceTowers.get(allianceId);
        if (towerAlliance == null) {
            synchronized (this) {
                if (towerAlliance == null) {
                    towerAlliance = new RoyalTowerAlliance(allianceId);
                    this.allianceTowers.put(allianceId, towerAlliance);
                }
            }
        }
        return towerAlliance;
    }

    public RoyalTowerUser getTower(long id) {
        RoyalTowerUser tower = this.towers.get(id);
        if (tower == null) {
            synchronized (this) {
                if (tower == null) {
                    tower = new RoyalTowerUser(id);
                    this.towers.put(id, tower);
                }
            }
        }
        return tower;
    }

    public void addRallyTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.isRallyTroop() && troopInfo.getStatus() == TroopStatus.rallying) {
            Set<Long> update = Sets.newHashSet();
            update.addAll(mapNode.getDefendTroops().values());
            update.add(mapNode.getUserId());

            notifyUpdate(troopInfo, update);
        }
    }

    public void removeRallyTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        if (troopInfo.isRallyTroop()) {
            Set<Long> delete = Sets.newHashSet();
            delete.addAll(mapNode.getDefendTroops().values());
            delete.add(mapNode.getUserId());

            notifyDelete(troopInfo, delete);
        }
    }

    public void beforeAddDefenceTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterAddDefenceTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (!RoyalTroopService.instance.isWithdraw(troopInfo)) {
            RoyalMapNode toNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
            for (Entry<Long, Long> entry : toNode.getMarchingTroops().entrySet()) {
                RoyalWarTroop temp = RoyalTroopService.instance.getTroopInfo(entry.getKey());
                if (temp == null)
                    return;
                if (RoyalTroopService.instance.isWithdraw(temp)) {
                    notifyDelete(temp, Sets.newHashSet(troopInfo.getUserId()));
                } else {
                    notifyUpdate(temp, troopInfo.getUserId());
                    RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getTroopRead(troopInfo.getId());
                    RoyalOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
                }
            }
        }
    }

    public void beforeRemoveDefenceTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterRemoveDefenceTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        RoyalWarNodeCity army = RoyalCityNodeService.instance.getCity(troopInfo.getUserId());
        Map<Long, Long> deleteTroops = Maps.newHashMap();
        if (troopInfo.getFromNodeId() != army.getNodeId()) {
            RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
            deleteTroops.putAll(fromNode.getMarchingTroops());
        }

        if (troopInfo.getToNodeId() != army.getNodeId()) {
            RoyalMapNode toNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
            deleteTroops.putAll(toNode.getMarchingTroops());
            deleteTroops.putAll(toNode.getWaitingAttackTroops());
            deleteTroops.putAll(toNode.getRallyingTroops());
        }

        notifyDelete(deleteTroops, troopInfo.getUserId());
        for (long tempId : deleteTroops.keySet()) {
            RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getTroopRead(tempId);
            RoyalOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
        }
    }

    public void addMarchingTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        Set<Long> delete = Sets.newHashSet();
        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());
        notifyDelete(troopInfo, delete);

        Set<Long> update = Sets.newHashSet();
        RoyalMapNode toNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        if (troopInfo.getMarchType() != MarchType.reinforce) {
            for (long tempId : toNode.getDefendTroops().values()) {
                if (RoyalBattleService.instance.isEnemy(troopInfo.getUserId(), tempId, troopInfo.getWarId())) {
                    update.add(tempId);
                }
            }
        }
        update.add(toNode.getUserId());
        notifyUpdate(troopInfo, update);

        if (RoyalTroopService.instance.isWithdraw(troopInfo)) {
            notifyDelete(fromNode.getMarchingTroops(), troopInfo.getUserId());
            notifyDelete(fromNode.getWaitingAttackTroops(), troopInfo.getUserId());
        }
    }

    public void removeMarchingTroop(RoyalMapNode mapNode, RoyalWarTroop troopInfo) {
        Set<Long> delete = Sets.newHashSet();

        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());

        RoyalMapNode toNode = RoyalMapNodeManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        delete.addAll(toNode.getDefendTroops().values());
        delete.add(toNode.getUserId());

        notifyDelete(troopInfo, delete);
    }

    private void notifyDelete(Map<Long, Long> troopMap, long uid) {
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER)
            return;
        RoyalTowerUser tower = getTower(uid);
        for (long tid : troopMap.keySet()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(tid);
            if (troopInfo == null)
                continue;
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    private void notifyUpdate(RoyalWarTroop troopInfo, long uid) {
        if (troopInfo == null)
            return;
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
            return;
        RoyalTowerUser tower = getTower(uid);
        tower.addWatchingTroop(troopInfo);
    }

    private void notifyUpdate(RoyalWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            notifyUpdate(troopInfo, uid);
        }
    }

    private void notifyDelete(RoyalWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
                continue;
            RoyalTowerUser tower = getTower(uid);
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    public void clear(long userId) {
        RoyalTowerUser tower = RoyalTowerManager.instance.getTower(userId);
        tower.clear();
    }

    public void processLogin(RoyalUserInfo user) {
        RoyalTowerUser tower = RoyalTowerManager.instance.getTower(user.getId());
        Map<Long, Long> userTroopMap = new HashMap<Long, Long>(tower.getTroops());
        for (long troopId : userTroopMap.keySet()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo == null) {
                tower.removeWatchingTroop(troopId);
            }
        }

        if (user.hasAlliance()) {
            RoyalTowerAlliance towerAlliance = this.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (long troopId : allianceTroopMap.keySet()) {
                long troopUserId = allianceTroopMap.get(troopId)[1];
                RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
                if (troopInfo == null) {
                    towerAlliance.removeWatchingTroop(troopId);
                }
            }
        }

    }

    public List<ViewWatcher> getWatchTroops(long userId) {
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(userId);
        RoyalTowerUser tower = RoyalTowerManager.instance.getTower(user.getId());
        Map<Long, Long> troopMap = new HashMap<Long, Long>(tower.getTroops());
        if (user.hasAlliance()) {
            RoyalTowerAlliance towerAlliance = RoyalTowerManager.instance.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (Entry<Long, Long[]> entry : allianceTroopMap.entrySet()) {
                troopMap.put(entry.getKey(), entry.getValue()[1]);
            }
        }

        List<ViewWatcher> watcher = Lists.newArrayList();
        for (Entry<Long, Long> entry : troopMap.entrySet()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(entry.getKey());
            if (troopInfo != null)
                watcher.add(RoyalViewService.instance.createWatcherView(user.getId(), troopInfo));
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
