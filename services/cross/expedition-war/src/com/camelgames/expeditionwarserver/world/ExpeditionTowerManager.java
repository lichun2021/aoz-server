package com.camelgames.expeditionwarserver.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionOptimizeManager;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class ExpeditionTowerManager {

    public static ExpeditionTowerManager instance = new ExpeditionTowerManager();
    private ConcurrentHashMap<Long, ExpeditionTowerUser> towers = new ConcurrentHashMap<Long, ExpeditionTowerUser>();
    private ConcurrentHashMap<Long, ExpeditionTowerAlliance> allianceTowers = new ConcurrentHashMap<Long, ExpeditionTowerAlliance>();

    public ExpeditionTowerAlliance getTowerAlliance(long allianceId) {
        ExpeditionTowerAlliance towerAlliance = this.allianceTowers.get(allianceId);
        if (towerAlliance == null) {
            synchronized (this) {
                if (towerAlliance == null) {
                    towerAlliance = new ExpeditionTowerAlliance(allianceId);
                    this.allianceTowers.put(allianceId, towerAlliance);
                }
            }
        }
        return towerAlliance;
    }

    public ExpeditionTowerUser getTower(long id) {
        ExpeditionTowerUser tower = this.towers.get(id);
        if (tower == null) {
            synchronized (this) {
                if (tower == null) {
                    tower = new ExpeditionTowerUser(id);
                    this.towers.put(id, tower);
                }
            }
        }
        return tower;
    }

    public void addRallyTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (troopInfo.isRallyTroop() && troopInfo.getStatus() == TroopStatus.rallying) {
            Set<Long> update = Sets.newHashSet();
            update.addAll(mapNode.getDefendTroops().values());
            update.add(mapNode.getUserId());

            notifyUpdate(troopInfo, update);
        }
    }

    public void removeRallyTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        if (troopInfo.isRallyTroop()) {
            Set<Long> delete = Sets.newHashSet();
            delete.addAll(mapNode.getDefendTroops().values());
            delete.add(mapNode.getUserId());

            notifyDelete(troopInfo, delete);
        }
    }

    public void beforeAddDefenceTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterAddDefenceTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (!ExpeditionTroopService.instance.isWithdraw(troopInfo)) {
            ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            for (Entry<Long, Long> entry : toNode.getMarchingTroops().entrySet()) {
                ExpeditionWarTroop temp = ExpeditionTroopService.instance.getTroopInfo(entry.getKey());
                if (temp == null)
                    return;
                if (ExpeditionTroopService.instance.isWithdraw(temp)) {
                    notifyDelete(temp, Sets.newHashSet(troopInfo.getUserId()));
                } else {
                    notifyUpdate(temp, troopInfo.getUserId());
                    ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(troopInfo.getId());
                    ExpeditionOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
                }
            }
        }
    }

    public void beforeRemoveDefenceTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterRemoveDefenceTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(troopInfo.getUserId());
        Map<Long, Long> deleteTroops = Maps.newHashMap();
        if (troopInfo.getFromNodeId() != army.getNodeId()) {
            ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
            deleteTroops.putAll(fromNode.getMarchingTroops());
        }

        if (troopInfo.getToNodeId() != army.getNodeId()) {
            ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            deleteTroops.putAll(toNode.getMarchingTroops());
            deleteTroops.putAll(toNode.getWaitingAttackTroops());
            deleteTroops.putAll(toNode.getRallyingTroops());
        }

        notifyDelete(deleteTroops, troopInfo.getUserId());
        for (long tempId : deleteTroops.keySet()) {
            ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(tempId);
            ExpeditionOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
        }
    }

    public void addMarchingTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        Set<Long> delete = Sets.newHashSet();
        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());
        notifyDelete(troopInfo, delete);

        Set<Long> update = Sets.newHashSet();
        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (troopInfo.getMarchType() != MarchType.reinforce) {
            for (long tempId : toNode.getDefendTroops().values()) {
                if (ExpeditionBattleService.instance.isEnemy(troopInfo.getUserId(), tempId)) {
                    update.add(tempId);
                }
            }
        }
        update.add(toNode.getUserId());
        notifyUpdate(troopInfo, update);

        if (ExpeditionTroopService.instance.isWithdraw(troopInfo)) {
            notifyDelete(fromNode.getMarchingTroops(), troopInfo.getUserId());
            notifyDelete(fromNode.getWaitingAttackTroops(), troopInfo.getUserId());
        }
    }

    public void removeMarchingTroop(ExpeditionMapNode mapNode, ExpeditionWarTroop troopInfo) {
        Set<Long> delete = Sets.newHashSet();

        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());

        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        delete.addAll(toNode.getDefendTroops().values());
        delete.add(toNode.getUserId());

        notifyDelete(troopInfo, delete);
    }

    private void notifyDelete(Map<Long, Long> troopMap, long uid) {
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER)
            return;
        ExpeditionTowerUser tower = getTower(uid);
        for (long tid : troopMap.keySet()) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(tid);
            if (troopInfo == null)
                continue;
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    private void notifyUpdate(ExpeditionWarTroop troopInfo, long uid) {
        if (troopInfo == null)
            return;
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
            return;
        ExpeditionTowerUser tower = getTower(uid);
        tower.addWatchingTroop(troopInfo);
    }

    private void notifyUpdate(ExpeditionWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            notifyUpdate(troopInfo, uid);
        }
    }

    private void notifyDelete(ExpeditionWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
                continue;
            ExpeditionTowerUser tower = getTower(uid);
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    public void clear(long userId) {
        ExpeditionTowerUser tower = ExpeditionTowerManager.instance.getTower(userId);
        tower.clear();
    }

    public void processLogin(ExpeditionUserInfo user) {
        ExpeditionTowerUser tower = ExpeditionTowerManager.instance.getTower(user.getId());
        Map<Long, Long> userTroopMap = new HashMap<Long, Long>(tower.getTroops());
        for (long troopId : userTroopMap.keySet()) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
            if (troopInfo == null) {
                tower.removeWatchingTroop(troopId);
            }
        }

        if (user.hasAlliance()) {
            ExpeditionTowerAlliance towerAlliance = this.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (long troopId : allianceTroopMap.keySet()) {
                long troopUserId = allianceTroopMap.get(troopId)[1];
                ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
                if (troopInfo == null) {
                    towerAlliance.removeWatchingTroop(troopId);
                }
            }
        }

    }

    public List<ViewWatcher> getWatchTroops(long userId) {
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(userId);
        ExpeditionTowerUser tower = ExpeditionTowerManager.instance.getTower(user.getId());
        Map<Long, Long> troopMap = new HashMap<Long, Long>(tower.getTroops());
        if (user.hasAlliance()) {
            ExpeditionTowerAlliance towerAlliance = ExpeditionTowerManager.instance.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (Entry<Long, Long[]> entry : allianceTroopMap.entrySet()) {
                troopMap.put(entry.getKey(), entry.getValue()[1]);
            }
        }

        List<ViewWatcher> watcher = Lists.newArrayList();
        for (Entry<Long, Long> entry : troopMap.entrySet()) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(entry.getKey());
            if (troopInfo != null)
                watcher.add(ExpeditionViewService.instance.createWatcherView(user.getId(), troopInfo));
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
