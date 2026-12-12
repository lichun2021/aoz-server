package com.camelgames.survialwarserver.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.world.MapOperation;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.SurvivalOptimizeManager;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.google.common.collect.Lists;

public class SurvivalAllianceBattleManager extends WorldSurvivalEntityProcessor<SurvivalAllianceBattle> {

    private long warId;

    public SurvivalAllianceBattleManager(long warId) {
        this.warId = warId;
    }

    private ConcurrentHashMap<Long, SurvivalAllianceBattle> allianceBattles = new ConcurrentHashMap<Long, SurvivalAllianceBattle>();

    public void refresh(SurvivalMapNode mapNode) {
//        if (mapNode.isNpc1() || mapNode.isEmpty()) {
//            return;
//        }
        refreshDefendAllianceBattle(mapNode);
        for (WorldSurvivalAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            refreshAttackAllianceBattle(attackAlliance, mapNode);
        }
    }

    public void add(SurvivalWarTroop troopInfo) {
        update(troopInfo, false);
    }

    public void delete(SurvivalWarTroop troopInfo) {
        update(troopInfo, true);
    }

    private void update(SurvivalWarTroop troopInfo, boolean remove) {
        List<MarchType> list = Lists.newArrayList(MarchType.spy);
        if (list.contains(troopInfo.getMarchType())) {
            return;
        }

        SurvivalMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !SurvivalTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        }

//        if (mapNode.isNpc1() || mapNode.isEmpty()) {
//            return;
//        }
//        if (mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId()) {
//            return;
//        }
        refresh(mapNode);
        if (SurvivalBattleService.instance.isEnemy(troopInfo, mapNode) ) {
            WorldSurvivalAlliance defendAlliance = WorldSurvivalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                SurvivalAllianceBattle defendAllianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getEnemyAttackingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getEnemyAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            WorldSurvivalAlliance troopAlliance = WorldSurvivalAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                SurvivalAllianceBattle attackAllianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(troopAlliance.getId());
                refreshAttackAllianceBattle(troopAlliance, mapNode);
                if (remove) {
                    attackAllianceBattle.getSelfAttackingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getSelfAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        } else {
            WorldSurvivalAlliance defendAlliance = WorldSurvivalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                SurvivalAllianceBattle defendAllianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getSelfDefendingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getSelfDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            for (WorldSurvivalAlliance attackAlliance : getAttackingAlliances(mapNode)) {
                SurvivalAllianceBattle attackAllianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
                if (remove) {
                    attackAllianceBattle.getEnemyDefendingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getEnemyDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        }
    }

    public List<WorldSurvivalAlliance> getAttackingAlliances(SurvivalMapNode mapNode) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        List<WorldSurvivalAlliance> ret = new ArrayList<WorldSurvivalAlliance>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            Long userId = entry.getValue();
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            }

            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(entry.getValue());
            if (user.hasAlliance()) {
                if (SurvivalBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
                    ret.add(WorldSurvivalAllianceManager.getInstance().getAllianceRead(user.getAllianceId()));
                }
            }
        }
        return ret;
    }

    private void refreshDefendAllianceBattle(SurvivalMapNode mapNode) {
        WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (alliance != null) {
            SurvivalAllianceBattle allianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.removeAllMapNodeTroops(mapNode.getId());
            if (SurvivalBattleService.instance.hasAttacking(mapNode)) {
                Map<Long, Long> attackTroops = getAllAttackingTroops(mapNode);
                Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
                for (Entry<Long, Long> entry : mapNode.getMarchingTroops().entrySet()) {
                    if (!SurvivalBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
                        defendTroops.put(entry.getKey(), entry.getValue());
                    }
                }

                for (long troopId : attackTroops.keySet()) {
                    allianceBattle.getEnemyAttackingTroops().put(troopId, new Long[] { mapNode.getId(), attackTroops.get(troopId) });
                }
                for (long troopId : defendTroops.keySet()) {
                    allianceBattle.getSelfDefendingTroops().put(troopId, new Long[] { mapNode.getId(), defendTroops.get(troopId) });
                }
            }
            allianceBattle.update();
        }
    }

    public void removeAllianceBattleWithDefendingTroop(SurvivalWarTroop troop, SurvivalMapNode mapNode) {
        WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            SurvivalAllianceBattle allianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getEnemyAttackingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == mapNode.getId()) {
                    allianceBattle.getEnemyAttackingTroops().remove(entry.getKey());
                    SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(entry.getKey());
                    WorldSurvivalAlliance enemyAlliance = WorldSurvivalAllianceManager.getInstance().getTroopAlliance(troopInfo);
                    if (enemyAlliance != null) {
                        SurvivalAllianceBattle enemyAllianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(enemyAlliance.getId());
                        enemyAllianceBattle.getSelfAttackingTroops().remove(entry.getKey());
                        enemyAllianceBattle.update();
                    }
                }
            }
            allianceBattle.getSelfDefendingTroops().remove(troop.getId());
            allianceBattle.update();
        }
    }

    public void refreshOnRemoveAttackingTroop(SurvivalWarTroop troop) {
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.isRallyTroop() ? troop.getRallyNodeId() : troop.getToNodeId());
        WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            SurvivalAllianceBattle allianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.getSelfAttackingTroops().remove(troop.getId());
            allianceBattle.update();
        }
        refresh(mapNode);
    }

    private void refreshAttackAllianceBattle(WorldSurvivalAlliance alliance, SurvivalMapNode mapNode) {
//        if (mapNode.isNpc1() || mapNode.isEmpty()) {
//            return;
//        }
        SurvivalAllianceBattle allianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
        allianceBattle.removeAllMapNodeTroops(mapNode.getId());
        if (SurvivalBattleService.instance.hasAttacking(mapNode)) {
            Map<Long, Long> attackTroops = getAttackingTroops(alliance, mapNode);
            Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
            for (long troopId : attackTroops.keySet()) {
                allianceBattle.getSelfAttackingTroops().put(troopId, new Long[] { mapNode.getId(), attackTroops.get(troopId) });
            }
            for (long troopId : defendTroops.keySet()) {
                allianceBattle.getEnemyDefendingTroops().put(troopId, new Long[] { mapNode.getId(), defendTroops.get(troopId) });
            }
        }
        allianceBattle.update();
    }

    public void updateAllianceBattleOnMapNodeDelete(SurvivalMapNode mapNode) {
//        if (mapNode.isNpc1() || mapNode.isEmpty()) {
//            return;
//        }
        WorldSurvivalAlliance defenderAlliance = WorldSurvivalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (defenderAlliance != null) {
            SurvivalAllianceBattle defenderAllianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defenderAlliance.getId());
            defenderAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            defenderAllianceBattle.update();
        }
        for (WorldSurvivalAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            SurvivalAllianceBattle attackAllianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
            attackAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            attackAllianceBattle.update();
        }
    }

    private Map<Long, Long> getAttackingTroops(WorldSurvivalAlliance alliance, SurvivalMapNode mapNode) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        Map<Long, Long> ret = new HashMap<Long, Long>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            if (entry.getValue() == UserInfo.NPC_USER) {
                // boss不做处理
                continue;
            }
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(entry.getValue());
            if (user.getAllianceId() == alliance.getId()) {
                SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(entry.getKey());
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && ingoreType.contains(marchingTroop.getMarchType())) {
                    continue;
                }
                ret.put(entry.getKey(), entry.getValue());
            }
        }
        return ret;
    }

    private Map<Long, Long> getAllAttackingTroops(SurvivalMapNode mapNode) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            Long marchUser = mapNode.getMarchingTroops().get(troopId);
            if (marchUser.equals(UserInfo.NPC_USER)) {
                ret.put(troopId, marchUser);
            } else {
                SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(troopId);
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && SurvivalBattleService.instance.isEnemy(mapNode.getMarchingTroops().get(troopId), mapNode) && !ingoreType.contains(marchingTroop.getMarchType())) {
                    ret.put(troopId, marchingTroop.getUserId());
                }
            }
        }
        ret.putAll(mapNode.getWaitingAttackTroops());
        return ret;
    }

    public ViewAllianceBattleTroop createAllianceBattleView(long allianceId, long userId, long troopId) {
        SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
        if (troopInfo == null) {
            return null;
        }
        ViewAllianceBattleTroop item = new ViewAllianceBattleTroop();
        SurvivalUserInfo troopUser = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        item.id = troopId;
        item.fromSWNodeId = fromNode.getId();
        item.toSWNodeId = toNode.getId();
//        double fromNodePos[] = WorldSurvivalMapManager.nodeToCenter(fromNode.getId());
//        item.fromSWX = fromNodePos[0];
//        item.fromSWY = fromNodePos[1];
        item.fromNodeType = GlobalType.mapSurvivalNode.id();
//        double toNodePos[] = WorldSurvivalMapManager.nodeToCenter(toNode.getId());
//        item.toSWX = toNodePos[0];
//        item.toSWY = toNodePos[1];
        item.toNodeType =  GlobalType.mapSurvivalNode.id();
        item.timeleft = troopInfo.getTimeLeft() / 1000;
        item.totalTime = troopInfo.getTotalTime() / 1000;
        item.status = troopInfo.getStatus().id();

//        boolean isEmptyNpc9Node = toNode.getDefendTroops().isEmpty() && toNode.isNpc9();
        item.isAttacker = SurvivalBattleService.instance.isEnemy(troopInfo, toNode);
        item.arriveTime = troopInfo.getEndMarchTime();
        if (troopUser.getId() == UserInfo.NPC_USER) {
            item.user = SurvivalViewService.instance.createNpcView(troopUser.getId());
        } else {
            item.user = SurvivalViewService.instance.createSimplestUserInfoView(troopUser.getId());
        }
        item.marchType = troopInfo.getMarchType();
        item.maxDefenceSoldierCount = SurvivalTroopService.instance.getReforcementSoliderMaxCount(toNode, null);

        if (allianceId == troopUser.getAllianceId()) {
            item.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
            item.power = (long)troopInfo.getPower();
        }
        if (item.isAttacker) {
            item.targetUser = SurvivalViewService.instance.createSimplestUserInfoView(toNode.getUserId());
        }
        return item;
    }

    @Override
    protected SurvivalAllianceBattle get(long id) {
        SurvivalAllianceBattle allianceBattle = allianceBattles.get(id);
        if (allianceBattle == null) {
            synchronized (this) {
                allianceBattle = new SurvivalAllianceBattle(id, warId);
                allianceBattle.create();
            }
        }
        return allianceBattle;
    }

    @Override
    protected void add(SurvivalAllianceBattle t) {
        allianceBattles.put(t.getId(), t);
        syncOperations(t);
    }

    @Override
    protected void update(SurvivalAllianceBattle t) {
        t.getSource().copyFrom(t);
        syncOperations(t);
    }

    private void syncOperations(SurvivalAllianceBattle t) {
        List<Long> list = SurvivalService.instance.findSurvivalMemberIdList(t.getId());
        List<Long> users = Lists.newArrayList();
        for (long userId : list) {
            if (WorldSurvivalUserManager.getInstance().joinWar(userId)) {
                users.add(userId);
            }
        }

        List<ViewAllianceBattleTroop> addViews = Lists.newArrayList();
        List<ViewAllianceBattleTroop> updateViews = Lists.newArrayList();
        List<Long> deleteViews = Lists.newArrayList();
        for (MapOperation<Long, Long[]> op : t.getOperations()) {
            switch (op.type) {
            case add:
                ViewAllianceBattleTroop view = createAllianceBattleView(t.getId(), op.value[1], op.key);
                if (view != null) {
                    addViews.add(view);
                }
                break;
            case remove:
                deleteViews.add(op.key);
                break;
            case update:
                ViewAllianceBattleTroop view2 = createAllianceBattleView(t.getId(), op.value[1], op.key);
                if (view2 != null) {
                    updateViews.add(view2);
                }
                break;
            }
        }
        SurvivalOptimizeManager.sendSyncAllianceBattle(users, addViews, updateViews, deleteViews);
    	
//    	 WorldSurvivalAlliance worldAlliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(t.getId());
//         if (worldAlliance != null) {
//             SurvivalBatchBattleOptimizeEvent.updateTip(worldAlliance.getMembers());
//         }
    }

    @Override
    protected void delete(SurvivalAllianceBattle t) {
        allianceBattles.remove(t.getId());
    }

    public SurvivalAllianceBattle getAllianceBattle(long id) {
        SurvivalAllianceBattle battle = WorldSurvivalEntityManager.instance.getEntity(SurvivalAllianceBattle.class, id, warId);
        if (battle == null) {
            return null;
        }
        return battle.begin(false);
    }

    public List<ViewAllianceBattleTroop> createAllianceBattleViewList(long userId) {
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(userId);
        if (user != null && user.hasAlliance()) {
            SurvivalAllianceBattle allianceBattle = this.getAllianceBattle(user.getAllianceId());
            Map<Long, Long> troopIds = allianceBattle.getAllTroopIds();
            List<ViewAllianceBattleTroop> views = new ArrayList<ViewAllianceBattleTroop>();
            for (long troopId : troopIds.keySet()) {
                ViewAllianceBattleTroop v = createAllianceBattleView(user.getAllianceId(), troopIds.get(troopId), troopId);
                if (v != null)
                    views.add(v);
            }
            return views;
        } else {
            return null;
        }
    }

    public boolean isUserInAllianceBattle(long userId) {
        boolean join = false;
        WorldSurvivalUser worldUser = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        if (worldUser.hasAlliance()) {
            SurvivalAllianceBattle allianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(worldUser.getAllianceId());
            if (allianceBattle != null) {
                Map<Long, Long> troopIds = allianceBattle.getAllTroopIds();
                for (long troopId : troopIds.keySet()) {
                    SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
                    if (troopInfo == null)
                        continue;
                    SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
                    SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
                    if (troopInfo.getStatus() == TroopStatus.marching && !SurvivalTroopService.instance.isWithdraw(troopInfo)) {
                        if (fromNode.getUserId() == userId || toNode.getUserId() == userId) {
                            join = true;
                            break;
                        }
                    }
                }
            }
        }
        return join;
    }

    public void removeAllianceBattleWithNode(long allianceId, long nodeId) {
        WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance != null) {
            SurvivalAllianceBattle allianceBattle = SurvivalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getSelfDefendingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == nodeId) {
                    allianceBattle.getSelfDefendingTroops().remove(entry.getKey());
                }
            }
            allianceBattle.update();
        }
    }

    public static SurvivalAllianceBattleManager getInstance(long warId) {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalAllianceBattle.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

    public boolean needSync(long userId) {
        return true;
    }

}
