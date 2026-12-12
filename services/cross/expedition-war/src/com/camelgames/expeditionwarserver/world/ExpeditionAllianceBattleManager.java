package com.camelgames.expeditionwarserver.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionOptimizeManager;
import com.camelgames.expeditionwarserver.service.ExpeditionRallyService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.world.MapOperation;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class ExpeditionAllianceBattleManager extends WorldExpeditionEntityProcessor<ExpeditionAllianceBattle> {

    private long warId;

    public ExpeditionAllianceBattleManager(long warId) {
        this.warId = warId;
    }

    private ConcurrentHashMap<Long, ExpeditionAllianceBattle> allianceBattles = new ConcurrentHashMap<Long, ExpeditionAllianceBattle>();

    public void refresh(ExpeditionMapNode mapNode) {
        if (mapNode.isEmpty()) {
            return;
        }
        refreshDefendAllianceBattle(mapNode);
        for (WorldExpeditionAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            refreshAttackAllianceBattle(attackAlliance, mapNode);
        }
    }

    public void add(ExpeditionWarTroop troopInfo) {
        update(troopInfo, false);
    }

    public void delete(ExpeditionWarTroop troopInfo) {
        update(troopInfo, true);
    }

    private void update(ExpeditionWarTroop troopInfo, boolean remove) {
        List<MarchType> list = Lists.newArrayList(MarchType.spy);
        if (list.contains(troopInfo.getMarchType())) {
            return;
        }

        ExpeditionMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !ExpeditionTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        }

        if (mapNode.isEmpty()) {
            return;
        }
        if (mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId()) {
            return;
        }
        refresh(mapNode);
        boolean isEmptyExpeditionNode = mapNode.getDefendTroops().isEmpty() && (mapNode.isExpeditionBaseTower() || mapNode.isExpeditionBuffTower() || mapNode.isExpeditionMine() || mapNode
                .isExpeditionWatchTower());
        if (ExpeditionBattleService.instance.isEnemy(troopInfo, mapNode) || isEmptyExpeditionNode) {
            WorldExpeditionAlliance defendAlliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                ExpeditionAllianceBattle defendAllianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getEnemyAttackingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getEnemyAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            WorldExpeditionAlliance troopAlliance = WorldExpeditionAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                ExpeditionAllianceBattle attackAllianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(troopAlliance.getId());
                refreshAttackAllianceBattle(troopAlliance, mapNode);
                if (remove) {
                    attackAllianceBattle.getSelfAttackingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getSelfAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        } else {
            WorldExpeditionAlliance defendAlliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                ExpeditionAllianceBattle defendAllianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getSelfDefendingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getSelfDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            for (WorldExpeditionAlliance attackAlliance : getAttackingAlliances(mapNode)) {
                ExpeditionAllianceBattle attackAllianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
                if (remove) {
                    attackAllianceBattle.getEnemyDefendingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getEnemyDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        }
    }

    public List<WorldExpeditionAlliance> getAttackingAlliances(ExpeditionMapNode mapNode) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getRallyingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        List<WorldExpeditionAlliance> ret = new ArrayList<WorldExpeditionAlliance>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            Long userId = entry.getValue();
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            }

            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(entry.getValue());
            if (user.hasAlliance()) {
                if (ExpeditionBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
                    ret.add(WorldExpeditionAllianceManager.getInstance().getAllianceRead(user.getAllianceId()));
                }
            }
        }
        return ret;
    }

    private void refreshDefendAllianceBattle(ExpeditionMapNode mapNode) {
        WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (alliance != null) {
            ExpeditionAllianceBattle allianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.removeAllMapNodeTroops(mapNode.getId());
            if (ExpeditionBattleService.instance.hasAttacking(mapNode)) {
                Map<Long, Long> attackTroops = getAllAttackingTroops(mapNode);
                Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
                for (Entry<Long, Long> entry : mapNode.getMarchingTroops().entrySet()) {
                    if (!ExpeditionBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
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

    public void removeAllianceBattleWithDefendingTroop(ExpeditionWarTroop troop, ExpeditionMapNode mapNode) {
        WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            ExpeditionAllianceBattle allianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getEnemyAttackingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == mapNode.getId()) {
                    allianceBattle.getEnemyAttackingTroops().remove(entry.getKey());
                    ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(entry.getKey());
                    WorldExpeditionAlliance enemyAlliance = WorldExpeditionAllianceManager.getInstance().getTroopAlliance(troopInfo);
                    if (enemyAlliance != null) {
                        ExpeditionAllianceBattle enemyAllianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(enemyAlliance.getId());
                        enemyAllianceBattle.getSelfAttackingTroops().remove(entry.getKey());
                        enemyAllianceBattle.update();
                    }
                }
            }
            allianceBattle.getSelfDefendingTroops().remove(troop.getId());
            allianceBattle.update();
        }
    }

    public void refreshOnRemoveAttackingTroop(ExpeditionWarTroop troop) {
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(troop.getWarId()).getMapNodeRead(troop.isRallyTroop() ? troop.getRallyNodeId() : troop.getToNodeId());
        WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            ExpeditionAllianceBattle allianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.getSelfAttackingTroops().remove(troop.getId());
            allianceBattle.update();
        }
        refresh(mapNode);
    }

    private void refreshAttackAllianceBattle(WorldExpeditionAlliance alliance, ExpeditionMapNode mapNode) {
        if (mapNode.isEmpty()) {
            return;
        }
        ExpeditionAllianceBattle allianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
        allianceBattle.removeAllMapNodeTroops(mapNode.getId());
        if (ExpeditionBattleService.instance.hasAttacking(mapNode)) {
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

    public void updateAllianceBattleOnMapNodeDelete(ExpeditionMapNode mapNode) {
        if (mapNode.isEmpty()) {
            return;
        }
        WorldExpeditionAlliance defenderAlliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (defenderAlliance != null) {
            ExpeditionAllianceBattle defenderAllianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defenderAlliance.getId());
            defenderAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            defenderAllianceBattle.update();
        }
        for (WorldExpeditionAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            ExpeditionAllianceBattle attackAllianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
            attackAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            attackAllianceBattle.update();
        }
    }

    private Map<Long, Long> getAttackingTroops(WorldExpeditionAlliance alliance, ExpeditionMapNode mapNode) {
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
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(entry.getValue());
            if (user.getAllianceId() == alliance.getId()) {
                ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(entry.getKey());
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && ingoreType.contains(marchingTroop.getMarchType())) {
                    continue;
                }
                ret.put(entry.getKey(), entry.getValue());
            }
        }
        return ret;
    }

    private Map<Long, Long> getAllAttackingTroops(ExpeditionMapNode mapNode) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            Long marchUser = mapNode.getMarchingTroops().get(troopId);
            if (marchUser.equals(UserInfo.NPC_USER)) {
                ret.put(troopId, marchUser);
            } else {
                ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(mapNode.getWarId()).getTroopRead(troopId);
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && ExpeditionBattleService.instance.isEnemy(mapNode.getMarchingTroops().get(troopId), mapNode) && !ingoreType.contains(marchingTroop.getMarchType())) {
                    ret.put(troopId, marchingTroop.getUserId());
                }
            }
        }
        ret.putAll(mapNode.getRallyingTroops());
        ret.putAll(mapNode.getWaitingAttackTroops());
        return ret;
    }

    public ViewAllianceBattleTroop createAllianceBattleView(long allianceId, long userId, long troopId) {
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
        if (troopInfo == null) {
            return null;
        }
        ViewAllianceBattleTroop item = new ViewAllianceBattleTroop();
        ExpeditionUserInfo troopUser = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        item.id = troopId;
        item.fromX = ExpeditionMapNode.idToX(fromNode.getId());
        item.fromY = ExpeditionMapNode.idToY(fromNode.getId());
        item.fromNodeType = fromNode.getTypeId();
        item.toX = ExpeditionMapNode.idToX(toNode.getId());
        item.toY = ExpeditionMapNode.idToY(toNode.getId());
        item.toNodeType = toNode.getTypeId();
        item.timeleft = troopInfo.getTimeLeft() / 1000;
        item.totalTime = troopInfo.getTotalTime() / 1000;
        item.status = troopInfo.getStatus().id();

        boolean isEmptyExpeditionNode = toNode.getDefendTroops().isEmpty() && (toNode.isExpeditionBaseTower() || toNode.isExpeditionBuffTower() || toNode.isExpeditionMine() || toNode
                .isExpeditionWatchTower());
        item.isAttacker = troopInfo.isRallyTroop() ? true : (ExpeditionBattleService.instance.isEnemy(troopInfo, toNode) || isEmptyExpeditionNode);
        item.arriveTime = troopInfo.getEndMarchTime();
        if (troopUser.getId() == UserInfo.NPC_USER) {
            item.user = ExpeditionViewService.instance.createNpcView(troopUser.getId());
        } else {
            item.user = ExpeditionViewService.instance.createSimplestUserInfoView(troopUser.getId());
//            WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
//            if (item.user != null && wu != null && !Strings.isNullOrEmpty(wu.getPetName())) {
//                item.user.battlePetName = wu.getPetName();
//            }
        }
        item.marchType = troopInfo.getMarchType();
        if (troopInfo.isRallyLeader() || troopInfo.isRallyPartner()) {
            item.rallyLeaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
        if (troopInfo.isRallyLeader()) {
            WorldExpeditionUser lu = WorldExpeditionUserManager.getInstance().getUserRead(troopInfo.getUserId());
            item.maxRallyTroopCount = lu.getMaxRallyTroop();
            item.maxRallySoldierCount = ExpeditionRallyService.instance.getMaxRallySoldierCount(userId);
        }
        item.maxDefenceSoldierCount = ExpeditionTroopService.instance.getReforcementSoliderMaxCount(toNode, null);

        if (allianceId == troopUser.getAllianceId()) {
            item.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
            item.power = (long)troopInfo.getPower();
        }
        if (item.isAttacker) {
            item.targetUser = ExpeditionViewService.instance.createSimplestUserInfoView(toNode.getUserId());
        }
        return item;
    }

    @Override
    protected ExpeditionAllianceBattle get(long id) {
        ExpeditionAllianceBattle allianceBattle = allianceBattles.get(id);
        if (allianceBattle == null) {
            synchronized (this) {
                allianceBattle = new ExpeditionAllianceBattle(id, warId);
                allianceBattle.create();
            }
        }
        return allianceBattle;
    }

    @Override
    protected void add(ExpeditionAllianceBattle t) {
        allianceBattles.put(t.getId(), t);
        syncOperations(t);
    }

    @Override
    protected void update(ExpeditionAllianceBattle t) {
        t.getSource().copyFrom(t);
        syncOperations(t);
    }

    private void syncOperations(ExpeditionAllianceBattle t) {
        List<Long> list = ExpeditionService.instance.findExpeditionMemberIdList(t.getId());
        List<Long> users = Lists.newArrayList();
        for (long userId : list) {
            if (ExpeditionService.instance.needSync(userId)) {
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
        ExpeditionOptimizeManager.sendSyncAllianceBattle(users, addViews, updateViews, deleteViews);
    }

    @Override
    protected void delete(ExpeditionAllianceBattle t) {
        allianceBattles.remove(t.getId());
    }

    public ExpeditionAllianceBattle getAllianceBattle(long id) {
        ExpeditionAllianceBattle battle = WorldExpeditionEntityManager.instance.getEntity(ExpeditionAllianceBattle.class, id, warId);
        if (battle == null) {
            return null;
        }
        return battle.begin(false);
    }

    public List<ViewAllianceBattleTroop> createAllianceBattleViewList(long userId) {
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(userId);
        if (user != null && user.hasAlliance()) {
            ExpeditionAllianceBattle allianceBattle = this.getAllianceBattle(user.getAllianceId());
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
        WorldExpeditionUser worldUser = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (worldUser.hasAlliance()) {
            ExpeditionAllianceBattle allianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(worldUser.getAllianceId());
            if (allianceBattle != null) {
                Map<Long, Long> troopIds = allianceBattle.getAllTroopIds();
                for (long troopId : troopIds.keySet()) {
                    ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
                    if (troopInfo == null)
                        continue;
                    ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
                    ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
                    if (troopInfo.getStatus() == TroopStatus.marching && !ExpeditionTroopService.instance.isWithdraw(troopInfo)) {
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
        WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance != null) {
            ExpeditionAllianceBattle allianceBattle = ExpeditionAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getSelfDefendingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == nodeId) {
                    allianceBattle.getSelfDefendingTroops().remove(entry.getKey());
                }
            }
            allianceBattle.update();
        }
    }

    public static ExpeditionAllianceBattleManager getInstance(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionAllianceBattle.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

    public boolean needSync(long userId) {
        return true;
    }

}
