package com.camelgames.royalwarserver.world;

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
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.world.MapOperation;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalOptimizeManager;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.google.common.collect.Lists;

public class RoyalAllianceBattleManager extends WorldRoyalEntityProcessor<RoyalAllianceBattle> {

    private long warId;

    public RoyalAllianceBattleManager(long warId) {
        this.warId = warId;
    }

    private ConcurrentHashMap<Long, RoyalAllianceBattle> allianceBattles = new ConcurrentHashMap<Long, RoyalAllianceBattle>();

    public void refresh(RoyalMapNode mapNode) {
        if (mapNode.isEmpty()) {
            return;
        }
        refreshDefendAllianceBattle(mapNode);
        for (WorldRoyalAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            refreshAttackAllianceBattle(attackAlliance, mapNode);
        }
    }

    public void add(RoyalWarTroop troopInfo) {
        update(troopInfo, false);
    }

    public void delete(RoyalWarTroop troopInfo) {
        update(troopInfo, true);
    }

    private void update(RoyalWarTroop troopInfo, boolean remove) {
        List<MarchType> list = Lists.newArrayList(MarchType.spy);
        if (list.contains(troopInfo.getMarchType())) {
            return;
        }

        RoyalMapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !RoyalTroopService.instance.isWithdraw(troopInfo)) {
            mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        }

        if (mapNode.isEmpty()) {
            return;
        }
        if (mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId()) {
            return;
        }
        refresh(mapNode);
        if (RoyalBattleService.instance.isEnemy(troopInfo, mapNode)) {
            WorldRoyalAlliance defendAlliance = WorldRoyalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                RoyalAllianceBattle defendAllianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getEnemyAttackingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getEnemyAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            WorldRoyalAlliance troopAlliance = WorldRoyalAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                RoyalAllianceBattle attackAllianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(troopAlliance.getId());
                refreshAttackAllianceBattle(troopAlliance, mapNode);
                if (remove) {
                    attackAllianceBattle.getSelfAttackingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getSelfAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        } else {
            WorldRoyalAlliance defendAlliance = WorldRoyalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                RoyalAllianceBattle defendAllianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getSelfDefendingTroops().remove(troopInfo.getId());
                } else {
                    defendAllianceBattle.getSelfDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                defendAllianceBattle.update();
            }
            for (WorldRoyalAlliance attackAlliance : getAttackingAlliances(mapNode)) {
                RoyalAllianceBattle attackAllianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
                if (remove) {
                    attackAllianceBattle.getEnemyDefendingTroops().remove(troopInfo.getId());
                } else {
                    attackAllianceBattle.getEnemyDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                }
                attackAllianceBattle.update();
            }
        }
    }

    public List<WorldRoyalAlliance> getAttackingAlliances(RoyalMapNode mapNode) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getRallyingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        List<WorldRoyalAlliance> ret = new ArrayList<WorldRoyalAlliance>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            Long userId = entry.getValue();
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            }

            WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(entry.getValue());
            if (user.hasAlliance()) {
                if (RoyalBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
                    ret.add(WorldRoyalAllianceManager.getInstance().getAllianceRead(user.getAllianceId()));
                }
            }
        }
        return ret;
    }

    private void refreshDefendAllianceBattle(RoyalMapNode mapNode) {
        WorldRoyalAlliance alliance = WorldRoyalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (alliance != null) {
            RoyalAllianceBattle allianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.removeAllMapNodeTroops(mapNode.getId());
            if (RoyalBattleService.instance.hasAttacking(mapNode)) {
                Map<Long, Long> attackTroops = getAllAttackingTroops(mapNode);
                Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
                for (Entry<Long, Long> entry : mapNode.getMarchingTroops().entrySet()) {
                    if (!RoyalBattleService.instance.isEnemy(entry.getValue(), mapNode)) {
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

    public void removeAllianceBattleWithDefendingTroop(RoyalWarTroop troop, RoyalMapNode mapNode) {
        WorldRoyalAlliance alliance = WorldRoyalAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            RoyalAllianceBattle allianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getEnemyAttackingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == mapNode.getId()) {
                    allianceBattle.getEnemyAttackingTroops().remove(entry.getKey());
                    RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(entry.getKey());
                    WorldRoyalAlliance enemyAlliance = WorldRoyalAllianceManager.getInstance().getTroopAlliance(troopInfo);
                    if (enemyAlliance != null) {
                        RoyalAllianceBattle enemyAllianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(enemyAlliance.getId());
                        enemyAllianceBattle.getSelfAttackingTroops().remove(entry.getKey());
                        enemyAllianceBattle.update();
                    }
                }
            }
            allianceBattle.getSelfDefendingTroops().remove(troop.getId());
            allianceBattle.update();
        }
    }

    public void refreshOnRemoveAttackingTroop(RoyalWarTroop troop) {
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(troop.getWarId(),troop.getBattleField()).getMapNodeRead(troop.isRallyTroop() ? troop.getRallyNodeId() : troop.getToNodeId());
        WorldRoyalAlliance alliance = WorldRoyalAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            RoyalAllianceBattle allianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            allianceBattle.getSelfAttackingTroops().remove(troop.getId());
            allianceBattle.update();
        }
        refresh(mapNode);
    }

    private void refreshAttackAllianceBattle(WorldRoyalAlliance alliance, RoyalMapNode mapNode) {
        if (mapNode.isEmpty()) {
            return;
        }
        RoyalAllianceBattle allianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
        allianceBattle.removeAllMapNodeTroops(mapNode.getId());
        if (RoyalBattleService.instance.hasAttacking(mapNode)) {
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

    public void updateAllianceBattleOnMapNodeDelete(RoyalMapNode mapNode) {
        if (mapNode.isEmpty()) {
            return;
        }
        WorldRoyalAlliance defenderAlliance = WorldRoyalAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (defenderAlliance != null) {
            RoyalAllianceBattle defenderAllianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(defenderAlliance.getId());
            defenderAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            defenderAllianceBattle.update();
        }
        for (WorldRoyalAlliance attackAlliance : getAttackingAlliances(mapNode)) {
            RoyalAllianceBattle attackAllianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(attackAlliance.getId());
            attackAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            attackAllianceBattle.update();
        }
    }

    private Map<Long, Long> getAttackingTroops(WorldRoyalAlliance alliance, RoyalMapNode mapNode) {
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
            WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(entry.getValue());
            if (user.getAllianceId() == alliance.getId()) {
                RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getTroopRead(entry.getKey());
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && ingoreType.contains(marchingTroop.getMarchType())) {
                    continue;
                }
                ret.put(entry.getKey(), entry.getValue());
            }
        }
        return ret;
    }

    private Map<Long, Long> getAllAttackingTroops(RoyalMapNode mapNode) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            Long marchUser = mapNode.getMarchingTroops().get(troopId);
            if (marchUser.equals(UserInfo.NPC_USER)) {
                ret.put(troopId, marchUser);
            } else {
                RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(mapNode.getWarId(),mapNode.getBattleField()).getTroopRead(troopId);
                List<MarchType> ingoreType = Lists.newArrayList(MarchType.spy);
                if (marchingTroop != null && RoyalBattleService.instance.isEnemy(mapNode.getMarchingTroops().get(troopId), mapNode) && !ingoreType.contains(marchingTroop.getMarchType())) {
                    ret.put(troopId, marchingTroop.getUserId());
                }
            }
        }
        ret.putAll(mapNode.getRallyingTroops());
        ret.putAll(mapNode.getWaitingAttackTroops());
        return ret;
    }

    public ViewAllianceBattleTroop createAllianceBattleView(long allianceId, long userId, long troopId) {
        RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
        if (troopInfo == null) {
            return null;
        }

        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(troopInfo.getWarId());
        if (war.inS3()) {
            return null;
        }

        ViewAllianceBattleTroop item = new ViewAllianceBattleTroop();
        RoyalUserInfo troopUser = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
        RoyalMapNode toNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        item.id = troopId;
        item.fromX = RoyalMapNode.idToX(fromNode.getId());
        item.fromY = RoyalMapNode.idToY(fromNode.getId());
        item.fromNodeType = fromNode.getTypeId();
        item.toX = RoyalMapNode.idToX(toNode.getId());
        item.toY = RoyalMapNode.idToY(toNode.getId());
        item.toNodeType = toNode.getTypeId();
        item.timeleft = troopInfo.getTimeLeft() / 1000;
        item.totalTime = troopInfo.getTotalTime() / 1000;
        item.status = troopInfo.getStatus().id();

        item.isAttacker = troopInfo.isRallyTroop() ? true : (RoyalBattleService.instance.isEnemy(troopInfo, toNode));
        item.arriveTime = troopInfo.getEndMarchTime();
        if (troopUser.getId() == UserInfo.NPC_USER) {
            item.user = RoyalViewService.instance.createNpcView(troopUser.getId());
        } else {
            item.user = RoyalViewService.instance.createSimplestUserInfoView(troopUser.getId());
            WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(userId);
        }
        item.marchType = troopInfo.getMarchType();
//        if (troopInfo.isRallyLeader() || troopInfo.isRallyPartner()) {
//            item.rallyLeaderTroopId = troopInfo.getLeaderRallyTroopId();
//        }
//        if (troopInfo.isRallyLeader()) {
//            WorldRoyalUser lu = WorldRoyalUserManager.getInstance().getUserRead(troopInfo.getUserId());
//            item.maxRallyTroopCount = lu.getMaxRallyTroop();
//            item.maxRallySoldierCount = RoyalRallyService.instance.getMaxRallySoldierCount(userId);
//        }
        item.maxDefenceSoldierCount = RoyalTroopService.instance.getReforcementSoliderMaxCount(toNode, null);

        if (allianceId == troopUser.getAllianceId()) {
            item.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
            item.power = (long) troopInfo.getPower();
        }
        if (item.isAttacker) {
            item.targetUser = RoyalViewService.instance.createSimplestUserInfoView(toNode.getUserId());
        }
//        if (troopInfo.getTotemGid() > 0) {
//            item.totemGid = troopInfo.getTotemGid();
//        }
        return item;
    }

    @Override
    protected RoyalAllianceBattle get(long id) {
        RoyalAllianceBattle allianceBattle = allianceBattles.get(id);
        if (allianceBattle == null) {
            synchronized (this) {
                allianceBattle = new RoyalAllianceBattle(id, warId);
                allianceBattle.create();
            }
        }
        return allianceBattle;
    }

    @Override
    protected void add(RoyalAllianceBattle t) {
        allianceBattles.put(t.getId(), t);
        syncOperations(t);
    }

    @Override
    protected void update(RoyalAllianceBattle t) {
        t.getSource().copyFrom(t);
        syncOperations(t);
    }

    private void syncOperations(RoyalAllianceBattle t) {
        List<Long> list = RoyalService.instance.findRoyalMemberIdList(t.getId());
        List<Long> users = Lists.newArrayList();
        for (long userId : list) {
            if (WorldRoyalUserManager.getInstance().joinWar(userId)) {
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
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(t.getWarId());
        if (war.inS3()) {
            addViews.clear();
            updateViews.clear();
        }
        RoyalOptimizeManager.sendSyncAllianceBattle(users, addViews, updateViews, deleteViews, t.getWarId());
    }

    @Override
    protected void delete(RoyalAllianceBattle t) {
        allianceBattles.remove(t.getId());
    }

    public RoyalAllianceBattle getAllianceBattle(long id) {
        RoyalAllianceBattle battle = WorldRoyalEntityManager.instance.getEntity(RoyalAllianceBattle.class, id, warId, WorldRoyalEntity.NoBattleField);
        if (battle == null) {
            return null;
        }
        return battle.begin(false);
    }

    public List<ViewAllianceBattleTroop> createAllianceBattleViewList(long userId) {
        RoyalUserInfo user = RoyalService.instance.findRoyalUser(userId);
        if (user != null && user.hasAlliance()) {
            RoyalAllianceBattle allianceBattle = this.getAllianceBattle(user.getAllianceId());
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
        WorldRoyalUser worldUser = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (worldUser.hasAlliance()) {
            RoyalAllianceBattle allianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(worldUser.getAllianceId());
            if (allianceBattle != null) {
                Map<Long, Long> troopIds = allianceBattle.getAllTroopIds();
                for (long troopId : troopIds.keySet()) {
                    RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
                    if (troopInfo == null)
                        continue;
                    RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
                    RoyalMapNode toNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
                    if (troopInfo.getStatus() == TroopStatus.marching && !RoyalTroopService.instance.isWithdraw(troopInfo)) {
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
        WorldRoyalAlliance alliance = WorldRoyalAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance != null) {
            RoyalAllianceBattle allianceBattle = RoyalAllianceBattleManager.getInstance(this.warId).getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getSelfDefendingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == nodeId) {
                    allianceBattle.getSelfDefendingTroops().remove(entry.getKey());
                }
            }
            allianceBattle.update();
        }
    }

    public static RoyalAllianceBattleManager getInstance(long warId) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalAllianceBattle.class, warId,WorldRoyalEntity.NoBattleField);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

    public boolean needSync(long userId) {
        return true;
    }

	@Override
	protected int getBattleField() {
		// TODO Auto-generated method stub
		return 0;
	}


}
