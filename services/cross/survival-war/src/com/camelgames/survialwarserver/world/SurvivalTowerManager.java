package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.SurvivalArmyService;
import com.camelgames.survialwarserver.service.SurvivalOptimizeManager;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SurvivalTowerManager {

    public static SurvivalTowerManager instance = new SurvivalTowerManager();
    private ConcurrentHashMap<Long, SurvivalTowerUser> towers = new ConcurrentHashMap<Long, SurvivalTowerUser>();
    private ConcurrentHashMap<Long, SurvivalTowerAlliance> allianceTowers = new ConcurrentHashMap<Long, SurvivalTowerAlliance>();

    public SurvivalTowerAlliance getTowerAlliance(long allianceId) {
        SurvivalTowerAlliance towerAlliance = this.allianceTowers.get(allianceId);
        if (towerAlliance == null) {
            synchronized (this) {
                if (towerAlliance == null) {
                    towerAlliance = new SurvivalTowerAlliance(allianceId);
                    this.allianceTowers.put(allianceId, towerAlliance);
                }
            }
        }
        return towerAlliance;
    }

    public SurvivalTowerUser getTower(long id) {
        SurvivalTowerUser tower = this.towers.get(id);
        if (tower == null) {
            synchronized (this) {
                if (tower == null) {
                    tower = new SurvivalTowerUser(id);
                    this.towers.put(id, tower);
                }
            }
        }
        return tower;
    }


    public void beforeAddDefenceTroop(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterAddDefenceTroop(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        if (!SurvivalTroopService.instance.isWithdraw(troopInfo)) {
            SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            for (Entry<Long, Long> entry : toNode.getMarchingTroops().entrySet()) {
                SurvivalWarTroop temp = SurvivalTroopService.instance.getTroopInfo(entry.getKey());
                if (temp == null)
                    return;
                if (SurvivalTroopService.instance.isWithdraw(temp)) {
                    notifyDelete(temp, Sets.newHashSet(troopInfo.getUserId()));
                } else {
                    notifyUpdate(temp, troopInfo.getUserId());
                    SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(troopInfo.getId());
                    SurvivalOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
                }
            }
        }
    }

    public void beforeRemoveDefenceTroop(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        removeMarchingTroop(mapNode, troopInfo);
    }

    public void afterRemoveDefenceTroop(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(troopInfo.getUserId());
        Map<Long, Long> deleteTroops = Maps.newHashMap();
        if (troopInfo.getFromNodeId() != army.getNodeId()) {
            SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
            deleteTroops.putAll(fromNode.getMarchingTroops());
        }

        if (troopInfo.getToNodeId() != army.getNodeId()) {
            SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            deleteTroops.putAll(toNode.getMarchingTroops());
            deleteTroops.putAll(toNode.getWaitingAttackTroops());
        }

        notifyDelete(deleteTroops, troopInfo.getUserId());
        for (long tempId : deleteTroops.keySet()) {
            SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(tempId);
            SurvivalOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
        }
    }

    public void addMarchingTroop(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        if (troopInfo == null)
            return;
        Set<Long> delete = Sets.newHashSet();
        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());
        notifyDelete(troopInfo, delete);

        Set<Long> update = Sets.newHashSet();
        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        if (troopInfo.getMarchType() != MarchType.reinforce) {
            for (long tempId : toNode.getDefendTroops().values()) {
                if (SurvivalBattleService.instance.isEnemy(troopInfo.getUserId(), tempId)) {
                    update.add(tempId);
                }
            }
        }
        update.add(toNode.getUserId());
        notifyUpdate(troopInfo, update);

        if (SurvivalTroopService.instance.isWithdraw(troopInfo)) {
            notifyDelete(fromNode.getMarchingTroops(), troopInfo.getUserId());
            notifyDelete(fromNode.getWaitingAttackTroops(), troopInfo.getUserId());
        }
    }

    public void removeMarchingTroop(SurvivalMapNode mapNode, SurvivalWarTroop troopInfo) {
        Set<Long> delete = Sets.newHashSet();

        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        delete.addAll(fromNode.getDefendTroops().values());
        delete.add(fromNode.getUserId());

        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(mapNode.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        delete.addAll(toNode.getDefendTroops().values());
        delete.add(toNode.getUserId());

        notifyDelete(troopInfo, delete);
    }

    private void notifyDelete(Map<Long, Long> troopMap, long uid) {
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid <= UserInfo.SW_MONSTER)
            return;
        SurvivalTowerUser tower = getTower(uid);
        for (long tid : troopMap.keySet()) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(tid);
            if (troopInfo == null)
                continue;
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    private void notifyUpdate(SurvivalWarTroop troopInfo, long uid) {
        if (troopInfo == null)
            return;
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid <= UserInfo.SW_MONSTER || uid == troopInfo.getUserId())
            return;
        SurvivalTowerUser tower = getTower(uid);
        tower.addWatchingTroop(troopInfo);
    }

    private void notifyUpdate(SurvivalWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            notifyUpdate(troopInfo, uid);
        }
    }

    private void notifyDelete(SurvivalWarTroop troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid <= UserInfo.SW_MONSTER || uid == troopInfo.getUserId())
                continue;
            SurvivalTowerUser tower = getTower(uid);
            tower.removeWatchingTroop(troopInfo.getId());
        }
    }

    public void clear(long userId) {
        SurvivalTowerUser tower = SurvivalTowerManager.instance.getTower(userId);
        tower.clear();
    }

    public void processLogin(SurvivalUserInfo user) {
        SurvivalTowerUser tower = SurvivalTowerManager.instance.getTower(user.getId());
        Map<Long, Long> userTroopMap = new HashMap<Long, Long>(tower.getTroops());
        for (long troopId : userTroopMap.keySet()) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
            if (troopInfo == null) {
                tower.removeWatchingTroop(troopId);
            }
        }

        if (user.hasAlliance()) {
            SurvivalTowerAlliance towerAlliance = this.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (long troopId : allianceTroopMap.keySet()) {
                long troopUserId = allianceTroopMap.get(troopId)[1];
                SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
                if (troopInfo == null) {
                    towerAlliance.removeWatchingTroop(troopId);
                }
            }
        }

    }

    public List<ViewWatcher> getWatchTroops(long userId) {
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(userId);
        SurvivalTowerUser tower = SurvivalTowerManager.instance.getTower(user.getId());
        Map<Long, Long> troopMap = new HashMap<Long, Long>(tower.getTroops());
        if (user.hasAlliance()) {
            SurvivalTowerAlliance towerAlliance = SurvivalTowerManager.instance.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (Entry<Long, Long[]> entry : allianceTroopMap.entrySet()) {
                troopMap.put(entry.getKey(), entry.getValue()[1]);
            }
        }

        List<ViewWatcher> watcher = Lists.newArrayList();
        for (Entry<Long, Long> entry : troopMap.entrySet()) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(entry.getKey());
            if (troopInfo != null)
                watcher.add(SurvivalViewService.instance.createWatcherView(user.getId(), troopInfo));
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
