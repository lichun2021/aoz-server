package com.camelgames.legendwarserver.world;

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
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.world.MapOperation;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.LegendOptimizeManager;
import com.camelgames.legendwarserver.service.LegendRallyService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.google.common.collect.Lists;

public class LegendAllianceBattleManager extends WorldLegendEntityProcessor<LegendAllianceBattle> {

    private long warId;

    public LegendAllianceBattleManager(long warId) {
        this.warId = warId;
    }

    private ConcurrentHashMap<Long, LegendAllianceBattle> allianceBattles = new ConcurrentHashMap<Long, LegendAllianceBattle>();

    public void refresh(LegendMapNode mapNode) {
        if (mapNode.isNpc1() || mapNode.isEmpty()) {
            return;
        }
        refreshDefendAllianceBattle(mapNode);
        for (WorldLegendAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            refreshAttackAllianceBattle(attackAlliance, mapNode);
        }
    }

    public void add(LegendWarTroop troopInfo) {
        update(troopInfo, false);
    }

    public void delete(LegendWarTroop troopInfo) {
        update(troopInfo, true);
    }

    private void update(LegendWarTroop troopInfo, boolean remove) {
        List<MarchType> list = Lists.newArrayList(MarchType.spy);
        if (list.contains(troopInfo.getMarchType())) {
            return;
        }

        LegendMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !LegendTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        }

        if (mapNode.isNpc1() || mapNode.isEmpty()) {
            return;
        }
        if (mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId()) {
            return;
        }
        refresh(mapNode);
        boolean isEmptyNpc9Node = mapNode.getDefendTroops().isEmpty() && mapNode.isNpc9();
        if (LegendBattleService.instance.isEnemy(troopInfo, mapNode) || isEmptyNpc9Node) {
            WorldLegendAlliance defendAlliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                LegendAllianceBattle defendAllianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getEnemyAttackingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getEnemyAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            WorldLegendAlliance troopAlliance = WorldLegendAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                LegendAllianceBattle attackAllianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(troopAlliance.getId());
                refreshAttackAllianceBattle(troopAlliance, mapNode);
                if (remove) {
                    attackAllianceBattle.getSelfAttackingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getSelfAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        } else {
            WorldLegendAlliance defendAlliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                LegendAllianceBattle defendAllianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getSelfDefendingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getSelfDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            for (WorldLegendAlliance attackAlliance : getAttackingAlliances(mapNode)) {
                LegendAllianceBattle attackAllianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
                if (remove) {
                    attackAllianceBattle.getEnemyDefendingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getEnemyDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        }
    }

    public List<WorldLegendAlliance> getAttackingAlliances(LegendMapNode mapNode) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getRallyingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        List<WorldLegendAlliance> ret = new ArrayList<WorldLegendAlliance>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            Long userId = entry.getValue();
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            }

            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(entry.getValue());
            if (user.hasAlliance()) {
                if (LegendBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
                    ret.add(WorldLegendAllianceManager.getInstance().getAllianceRead(user.getAllianceId()));
                }
            }
        }
        return ret;
    }

    private void refreshDefendAllianceBattle(LegendMapNode mapNode) {
        WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (alliance != null) {
            LegendAllianceBattle allianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.removeAllMapNodeTroops(mapNode.getId());
            if (LegendBattleService.instance.hasAttacking(mapNode)) {
                Map<Long, Long> attackTroops = getAllAttackingTroops(mapNode);
                Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
                for (Entry<Long, Long> entry : mapNode.getMarchingTroops().entrySet()) {
                    if (!LegendBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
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

    public void removeAllianceBattleWithDefendingTroop(LegendWarTroop troop, LegendMapNode mapNode) {
        WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            LegendAllianceBattle allianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getEnemyAttackingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == mapNode.getId()) {
                    allianceBattle.getEnemyAttackingTroops().remove(entry.getKey());
                    LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(entry.getKey());
                    WorldLegendAlliance enemyAlliance = WorldLegendAllianceManager.getInstance().getTroopAlliance(troopInfo);
                    if (enemyAlliance != null) {
                        LegendAllianceBattle enemyAllianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(enemyAlliance.getId());
                        enemyAllianceBattle.getSelfAttackingTroops().remove(entry.getKey());
                        enemyAllianceBattle.update();
                    }
                }
            }
            allianceBattle.getSelfDefendingTroops().remove(troop.getId());
            allianceBattle.update();
        }
    }

    public void refreshOnRemoveAttackingTroop(LegendWarTroop troop) {
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.isRallyTroop() ? troop.getRallyNodeId() : troop.getToNodeId());
        WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            LegendAllianceBattle allianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.getSelfAttackingTroops().remove(troop.getId());
            allianceBattle.update();
        }
        refresh(mapNode);
    }

    private void refreshAttackAllianceBattle(WorldLegendAlliance alliance, LegendMapNode mapNode) {
        if (mapNode.isNpc1() || mapNode.isEmpty()) {
            return;
        }
        LegendAllianceBattle allianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
        allianceBattle.removeAllMapNodeTroops(mapNode.getId());
        if (LegendBattleService.instance.hasAttacking(mapNode)) {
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

    public void updateAllianceBattleOnMapNodeDelete(LegendMapNode mapNode) {
        if (mapNode.isNpc1() || mapNode.isEmpty()) {
            return;
        }
        WorldLegendAlliance defenderAlliance = WorldLegendAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (defenderAlliance != null) {
            LegendAllianceBattle defenderAllianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defenderAlliance.getId());
            defenderAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            defenderAllianceBattle.update();
        }
        for (WorldLegendAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            LegendAllianceBattle attackAllianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
            attackAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            attackAllianceBattle.update();
        }
    }

    private Map<Long, Long> getAttackingTroops(WorldLegendAlliance alliance, LegendMapNode mapNode) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getRallyingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        Map<Long, Long> ret = new HashMap<Long, Long>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            if (entry.getValue() == UserInfo.NPC_USER) {
                // boss不做处理
                continue;
            }
            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(entry.getValue());
            if (user.getAllianceId() == alliance.getId()) {
                LegendMarchingTroop marchingTroop = LegendMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(entry.getKey());
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && ingoreType.contains(marchingTroop.getMarchType())) {
                    continue;
                }
                ret.put(entry.getKey(), entry.getValue());
            }
        }
        return ret;
    }

    private Map<Long, Long> getAllAttackingTroops(LegendMapNode mapNode) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            Long marchUser = mapNode.getMarchingTroops().get(troopId);
            if (marchUser.equals(UserInfo.NPC_USER)) {
                ret.put(troopId, marchUser);
            } else {
                LegendMarchingTroop marchingTroop = LegendMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(troopId);
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && LegendBattleService.instance.isEnemy(mapNode.getMarchingTroops().get(troopId), mapNode) && !ingoreType.contains(marchingTroop.getMarchType())) {
                    ret.put(troopId, marchingTroop.getUserId());
                }
            }
        }
        ret.putAll(mapNode.getRallyingTroops());
        ret.putAll(mapNode.getWaitingAttackTroops());
        return ret;
    }

    public ViewAllianceBattleTroop createAllianceBattleView(long allianceId, long userId, long troopId) {
        LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
        if (troopInfo == null) {
            return null;
        }
        ViewAllianceBattleTroop item = new ViewAllianceBattleTroop();
        LegendUserInfo troopUser = LegendService.instance.findLegendUser(troopInfo.getUserId());
        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        item.id = troopId;
        item.fromX = LegendMapNode.idToX(fromNode.getId());
        item.fromY = LegendMapNode.idToY(fromNode.getId());
        item.fromNodeType = fromNode.getTypeId();
        item.toX = LegendMapNode.idToX(toNode.getId());
        item.toY = LegendMapNode.idToY(toNode.getId());
        item.toNodeType = toNode.getTypeId();
        item.timeleft = troopInfo.getTimeLeft() / 1000;
        item.totalTime = troopInfo.getTotalTime() / 1000;
        item.status = troopInfo.getStatus().id();

        boolean isEmptyNpc9Node = toNode.getDefendTroops().isEmpty() && toNode.isNpc9();
        item.isAttacker = troopInfo.isRallyTroop() ? true : (LegendBattleService.instance.isEnemy(troopInfo, toNode) || isEmptyNpc9Node);
        item.arriveTime = troopInfo.getEndMarchTime();
        if (troopUser.getId() == UserInfo.NPC_USER) {
            item.user = LegendViewService.instance.createNpcView(troopUser.getId());
        } else {
            item.user = LegendViewService.instance.createSimplestUserInfoView(troopUser.getId());
        }
        item.marchType = troopInfo.getMarchType();
        if (troopInfo.isRallyLeader() || troopInfo.isRallyPartner()) {
            item.rallyLeaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
        if (troopInfo.isRallyLeader()) {
            WorldLegendUser lu = WorldLegendUserManager.getInstance().getUserRead(troopInfo.getUserId());
            item.maxRallyTroopCount = lu.getMaxRallyTroop();
            item.maxRallySoldierCount = LegendRallyService.instance.getMaxRallySoldierCount(userId);
        }
        item.maxDefenceSoldierCount = LegendTroopService.instance.getReforcementSoliderMaxCount(toNode, null);

        if (allianceId == troopUser.getAllianceId()) {
            item.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
            item.power = (long)troopInfo.getPower();
        }
        if (item.isAttacker) {
            item.targetUser = LegendViewService.instance.createSimplestUserInfoView(toNode.getUserId());
        }
        return item;
    }

    @Override
    protected LegendAllianceBattle get(long id) {
        LegendAllianceBattle allianceBattle = allianceBattles.get(id);
        if (allianceBattle == null) {
            synchronized (this) {
                allianceBattle = new LegendAllianceBattle(id, warId);
                allianceBattle.create();
            }
        }
        return allianceBattle;
    }

    @Override
    protected void add(LegendAllianceBattle t) {
        allianceBattles.put(t.getId(), t);
        syncOperations(t);
    }

    @Override
    protected void update(LegendAllianceBattle t) {
        t.getSource().copyFrom(t);
        syncOperations(t);
    }

    private void syncOperations(LegendAllianceBattle t) {
        List<Long> list = LegendService.instance.findLegendMemberIdList(t.getId());
        List<Long> users = Lists.newArrayList();
        for (long userId : list) {
            if (WorldLegendUserManager.getInstance().joinWar(userId)) {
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
        LegendOptimizeManager.sendSyncAllianceBattle(users, addViews, updateViews, deleteViews);
    }

    @Override
    protected void delete(LegendAllianceBattle t) {
        allianceBattles.remove(t.getId());
    }

    public LegendAllianceBattle getAllianceBattle(long id) {
        LegendAllianceBattle battle = WorldLegendEntityManager.instance.getEntity(LegendAllianceBattle.class, id, warId);
        if (battle == null) {
            return null;
        }
        return battle.begin(false);
    }

    public List<ViewAllianceBattleTroop> createAllianceBattleViewList(long userId) {
        LegendUserInfo user = LegendService.instance.findLegendUser(userId);
        if (user != null && user.hasAlliance()) {
            LegendAllianceBattle allianceBattle = this.getAllianceBattle(user.getAllianceId());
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
        WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (worldUser.hasAlliance()) {
            LegendAllianceBattle allianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(worldUser.getAllianceId());
            if (allianceBattle != null) {
                Map<Long, Long> troopIds = allianceBattle.getAllTroopIds();
                for (long troopId : troopIds.keySet()) {
                    LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
                    if (troopInfo == null)
                        continue;
                    LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
                    LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
                    if (troopInfo.getStatus() == TroopStatus.marching && !LegendTroopService.instance.isWithdraw(troopInfo)) {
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
        WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance != null) {
            LegendAllianceBattle allianceBattle = LegendAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getSelfDefendingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == nodeId) {
                    allianceBattle.getSelfDefendingTroops().remove(entry.getKey());
                }
            }
            allianceBattle.update();
        }
    }

    public static LegendAllianceBattleManager getInstance(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendAllianceBattle.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

    public boolean needSync(long userId) {
        return true;
    }

}
