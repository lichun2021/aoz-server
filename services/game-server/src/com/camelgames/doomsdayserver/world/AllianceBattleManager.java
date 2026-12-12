package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCrossVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ForceRemoveAllianceBattle;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncAlliBattleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class AllianceBattleManager extends WorldEntityProcessor<AllianceBattle> {
    private ConcurrentHashMap<Long, AllianceBattle> allianceBattles = new ConcurrentHashMap<Long, AllianceBattle>();

    public void refresh(MapNode mapNode) {
        if (mapNode.isNpc1() || mapNode.isEmpty() || mapNode.isWorldBoss()) {
            return;
        }
        refreshDefendAllianceBattle(mapNode);
        for (WorldAlliance attackAlliance : getAttackingAlliances(mapNode, false)) {
            refreshAttackAllianceBattle(attackAlliance, mapNode);
        }
    }

    public void add(TroopInfo troopInfo) {
        update(troopInfo, false);
    }

    public void delete(TroopInfo troopInfo) {
        update(troopInfo, true);
    }

    /**
     * 判断troopInfo 是否是进攻联盟超级矿的部队
     *
     * 当联盟超级矿为空的时候， BattleService.isEnemy没法正确判断troop和node的敌对关系
     *
     * @param troopInfo
     * @param mapNode
     * @return
     */
    private boolean isAttackSuperResourceMine(TroopInfo troopInfo, MapNode mapNode) {
        if (mapNode.isSuperResourceNode()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(troopInfo.getUserId());
            if (user.hasAlliance()) {
                return !TerritoryManager.instance.isMapNodeInTerritory(mapNode.getId(), user.getAllianceId());
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    private void removeSelfAllianceTroop(TroopInfo troopInfo) {
        WorldUser user = WorldUserManager.getInstance().get(troopInfo.getUserId());
        if (user != null && user.hasAlliance()) {
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(user.getAllianceId());
            boolean update = false;
            if (allianceBattle.getSelfAttackingTroops().exists(troopInfo.getId())) {
                allianceBattle.getSelfAttackingTroops().remove(troopInfo.getId());
                update = true;
                LoggerService.debug("AllianceBattleManager.removeSelfAttackingTroop remove troop. alliance={}, troopId={}", user.getAllianceId(),
                        troopInfo.getId());
            }
            if (allianceBattle.getSelfDefendingTroops().exists(troopInfo.getId())) {
                allianceBattle.getSelfDefendingTroops().remove(troopInfo.getId());
                update = true;
                LoggerService.debug("AllianceBattleManager.removeSelfDefedingTroop remove troop. alliance={}, troopId={}", user.getAllianceId(),
                        troopInfo.getId());
            }
            if (update) {
                allianceBattle.update();
            }
        }
    }

    private void update(TroopInfo troopInfo, boolean remove) {
        List<MarchType> list = Lists.newArrayList(MarchType.spy, MarchType.transport, MarchType.crownMarch, MarchType.allianceNpc, MarchType.attackAllianceNpc, MarchType.visitNpc,
                MarchType.challengeNpc4, MarchType.attackNpc6, MarchType.remKill, MarchType.attackPveChapter, MarchType.unlockHighEnergeOre,
                MarchType.farmHighEnergeOre);
        if (list.contains(troopInfo.getMarchType())) {
            return;
        }

        MapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !TroopService.instance.isWithdraw(troopInfo) && !remove) {
            /**
             * remove条件判断是后加的
             * 
             * 对于rally leader, 集结阶段, from 是leader city， to
             * 和rallyNodeId都是集结目标点，行军阶段保持不变 对于rally partner, 集结阶段, from是partner
             * city, to是leader city, 行军阶段, from 是leader city, to 是rallyNodeId
             * 
             * 考虑一个场景, rally leader 取消集结，退盟，加入敌对联盟，rally parnter的部队到达rally
             * leader的城市以后触发withdraw操作, remove=true 这个时候需要处理的是to节点而不是rallyNode
             */
            mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        }

        // 联盟boss进攻不产生联盟事件
        if (mapNode.isAllianceFlagInBossWar() && (troopInfo.getMarchType() == MarchType.attackAllianceNpc || troopInfo.getMarchType() == MarchType.reinforce || troopInfo
                .getMarchType() == MarchType.attack)) {
            AllianceMapNode allianceNode = (AllianceMapNode) mapNode;
            WorldUser user = WorldUserManager.getInstance().get(troopInfo.getUserId());
            if (user.getAllianceId() == allianceNode.getAllianceId()) {
                return;
            }
        }

        if (mapNode.isNpc1() || mapNode.isEmpty() || mapNode.isWorldBoss()) {
            return;
        }
        if (mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId()) {
            if (remove) {
                removeSelfAllianceTroop(troopInfo);
            }
            return;
        }
        refresh(mapNode);
        boolean isEmptyKingdomNode = mapNode.getDefendTroops().isEmpty() && (mapNode.isKingdomNode() || mapNode.isKingdomTower() || mapNode.isKingdomNode());
        boolean isEmptyViceCityNode = mapNode.getDefendTroops().isEmpty() && mapNode.isViceCityNode();

        if (BattleService.instance.isEnemy(troopInfo, mapNode) || isEmptyKingdomNode || isEmptyViceCityNode || isAttackSuperResourceMine(troopInfo, mapNode)) {
            WorldAlliance defendAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                AllianceBattle defendAllianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(defendAlliance.getId());
                if (remove) {
                    defendAllianceBattle.getEnemyAttackingTroops().remove(troopInfo.getId());
                    LoggerService.debug("AllianceBattleManager.update defendAllianceBattle.getEnemyAttackingTroops remove troop. alliance={}, troopId={}",
                            defendAlliance.getId(), troopInfo.getId());
                } else {
                    defendAllianceBattle.getEnemyAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                    LoggerService.debug(
                            "AllianceBattleManager.update defendAllianceBattle.getEnemyAttackingTroops update troop. alliance={}, troopId={}, mapNode={}",
                            defendAlliance.getId(), troopInfo.getId(), mapNode.getId());
                }
                defendAllianceBattle.update();
            }
            WorldAlliance troopAlliance = WorldAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                AllianceBattle attackAllianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(troopAlliance.getId());
                refreshAttackAllianceBattle(troopAlliance, mapNode);
                if (remove) {
                    attackAllianceBattle.getSelfAttackingTroops().remove(troopInfo.getId());
                    LoggerService.debug("AllianceBattleManager.update attackAllianceBattle.getSelfAttackingTroops remove troop. alliance={}, troopId={}",
                            troopAlliance.getId(), troopInfo.getId());
                } else {
                    attackAllianceBattle.getSelfAttackingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                    LoggerService.debug(
                            "AllianceBattleManager.update attackAllianceBattle.getSelfAttackingTroops update troop. alliance={}, troopId={}, mapNode={}",
                            troopAlliance.getId(), troopInfo.getId(), mapNode.getId());
                }
                attackAllianceBattle.update();
            }
        } else {
            long defendAllianceId = WorldAllianceManager.getInstance().getMapNodeAllianceId(mapNode);
            if (defendAllianceId > 0) {
                AllianceBattle defendAllianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(defendAllianceId);
                if (remove) {
                    defendAllianceBattle.getSelfDefendingTroops().remove(troopInfo.getId());
                    LoggerService.debug("AllianceBattleManager.update defendAllianceBattle.getSelfDefendingTroops remove troop. alliance={}, troopId={}",
                            defendAllianceId, troopInfo.getId());
                } else {
                    defendAllianceBattle.getSelfDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                    LoggerService.debug(
                            "AllianceBattleManager.update defendAllianceBattle.getSelfDefendingTroops update troop. alliance={}, troopId={}, mapNode={}",
                            defendAllianceId, troopInfo.getId(), mapNode.getId());
                }
                defendAllianceBattle.update();
            }
            for (long attackAllianceId : getAttackingAllianceIdList(mapNode)) {
                AllianceBattle attackAllianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(attackAllianceId);
                if (remove) {
                    attackAllianceBattle.getEnemyDefendingTroops().remove(troopInfo.getId());
                    LoggerService.debug("AllianceBattleManager.update attackAllianceBattle.getEnemyDefendingTroops remove troop. alliance={}, troopId={}",
                            attackAllianceId, troopInfo.getId());

                } else {
                    attackAllianceBattle.getEnemyDefendingTroops().update(troopInfo.getId(), new Long[] { mapNode.getId(), troopInfo.getUserId() });
                    LoggerService.debug(
                            "AllianceBattleManager.update attackAllianceBattle.getEnemyDefendingTroops update troop. alliance={}, troopId={}, mapNode={}",
                            attackAllianceId, troopInfo.getId(), mapNode.getId());

                }
                attackAllianceBattle.update();
            }
        }
    }

    public List<Long> getAttackingAllianceIdList(MapNode mapNode) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getRallyingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        List<Long> ret = new ArrayList<Long>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            Long userId = entry.getValue();
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            }

            WorldUser user = WorldUserManager.getInstance().getUserRead(entry.getValue());
            if (user.hasAlliance()) {
                if (BattleService.instance.isEnemy(entry.getValue(), mapNode)) {
                    ret.add(user.getAllianceId());
                }
            }
        }
        return ret;
    }

    /**
     *
     * @param mapNode
     * @param enemyOnly:
     *            是否一定要确认强制敌我关系才算AttackingAlliances
     * @return
     */
    public List<WorldAlliance> getAttackingAlliances(MapNode mapNode, boolean enemyOnly) {
        Map<Long, Long> troops = new HashMap<Long, Long>();
        troops.putAll(mapNode.getMarchingTroops());
        troops.putAll(mapNode.getRallyingTroops());
        troops.putAll(mapNode.getWaitingAttackTroops());
        List<WorldAlliance> ret = new ArrayList<WorldAlliance>();
        for (Entry<Long, Long> entry : troops.entrySet()) {
            Long userId = entry.getValue();
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            }

            WorldUser user = WorldUserManager.getInstance().getUserRead(entry.getValue());
            if (user.hasAlliance()) {
                boolean needAdd = BattleService.instance.isEnemy(user.getId(), mapNode);
                if (!needAdd && !enemyOnly) {
                    needAdd = mapNode.isResourceNode() && mapNode.getFirstDefenceUser() <= 0; //对于无人占领的矿也被看作是进攻一方，需要强制刷新
                }
                if (needAdd) {
                    ret.add(WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId()));
                }
            }
        }
        return ret;
    }

    private boolean hasAttacking(MapNode node) {
        if (!node.getRallyingTroops().isEmpty()) {
            return true;
        }
        boolean isEmptyKingdomNode = node.getDefendTroops().isEmpty() && (node.isKingdomNode() || node.isKingdomTower() || node.isViceCityNode());
        if (isEmptyKingdomNode && !node.getMarchingTroops().isEmpty()) {
            return true;
        }

        for (long troopId : node.getMarchingTroops().keySet()) {
            Long userId = node.getMarchingTroops().get(troopId);
            if (BattleService.instance.isEnemy(userId, node)) {
                if (userId != UserInfo.NO_USER && userId != UserInfo.NPC_USER) { //正常部队
                    return true;
                }
            }
        }
        return false;
    }

    private void refreshDefendAllianceBattle(MapNode mapNode) {
        long allianceId = WorldAllianceManager.getInstance().getMapNodeAllianceId(mapNode);
        if (allianceId > 0) {
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(allianceId);
            allianceBattle.removeAllMapNodeTroops(mapNode.getId());
            if (hasAttacking(mapNode)) { //领地守卫战的进攻不计入联盟战争
                Map<Long, Long> attackTroops = getAllAttackingTroops(mapNode);
                Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
                for (Entry<Long, Long> entry : mapNode.getMarchingTroops().entrySet()) {
                    long troopId = entry.getKey();
                    long userId = entry.getValue();
                    if (!BattleService.instance.isEnemy(userId, mapNode) && !isMarchTroopInIgnoreTypes(troopId)) {
                        defendTroops.put(entry.getKey(), entry.getValue());
                    }
                }

                for (long troopId : attackTroops.keySet()) {
                    Long userId = attackTroops.get(troopId);
                    if (userId != null && (userId.longValue() == UserInfo.NO_USER || userId.longValue() == UserInfo.NPC_USER)) {
                        MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopRead(troopId);
                        if (marchingTroop != null && marchingTroop.getMarchType() == MarchType.allianceNpc) {
                            continue; //忽略丧尸暴动的怪物攻击
                        }
                    }
                    allianceBattle.getEnemyAttackingTroops().put(troopId, new Long[] { mapNode.getId(), userId });
                    LoggerService.debug("refreshDefendAllianceBattle EnemyAttackingTroops add troop. alliance={}, troopId={}, user={}", allianceId, troopId,
                            userId);
                }
                if (attackTroops.size() > 0) {
                    for (long troopId : defendTroops.keySet()) {
                        allianceBattle.getSelfDefendingTroops().put(troopId, new Long[] { mapNode.getId(), defendTroops.get(troopId) });
                        LoggerService.debug("refreshDefendAllianceBattle SelfDefendingTroops add troop. alliance={}, troopId={}", allianceId, troopId);
                    }
                }
            }
            allianceBattle.update();
        }
    }

    public void removeAllianceBattleWithDefendingTroop(TroopInfo troop, MapNode mapNode) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(alliance.getId());
            Map<Long, Long[]> map = new HashMap<Long, Long[]>(allianceBattle.getEnemyAttackingTroops().getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == mapNode.getId()) {
                    allianceBattle.getEnemyAttackingTroops().remove(entry.getKey());
                    LoggerService.debug("removeAllianceBattleWithDefendingTroop EnemyAttackingTroops remove troop. alliance={}, troopId={}", alliance.getId(),
                            entry.getKey());
                    TroopInfo troopInfo = TroopService.instance.getTroopInfo(entry.getValue()[1], entry.getKey());
                    WorldAlliance enemyAlliance = WorldAllianceManager.getInstance().getTroopAlliance(troopInfo);
                    if (enemyAlliance != null) {
                        AllianceBattle enemyAllianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(enemyAlliance.getId());
                        enemyAllianceBattle.getSelfAttackingTroops().remove(entry.getKey());
                        LoggerService.debug("removeAllianceBattleWithDefendingTroop SelfAttackingTroops remove troop. alliance={}, troopId={}",
                                enemyAlliance.getId(), entry.getKey());
                        enemyAllianceBattle.update();
                    }
                }
            }
            allianceBattle.getSelfDefendingTroops().remove(troop.getId());
            LoggerService.debug("removeAllianceBattleWithDefendingTroop SelfDefendingTroops remove troop. alliance={}, troopId={}", alliance.getId(),
                    troop.getId());
            allianceBattle.update();
        }
    }

    public void refreshOnRemoveAttackingTroop(TroopInfo troop) {
        MapNode mapNode = MapNodeManager.getInstance()
                .getMapNodeRead(troop.isRallyTroop() && !TroopService.instance.isToSelfCity(troop) ? troop.getRallyNodeId() : troop.getToNodeId());
        WorldAlliance alliance = WorldAllianceManager.getInstance().getTroopAlliance(troop);
        if (alliance != null) {
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(alliance.getId());
            allianceBattle.getSelfAttackingTroops().remove(troop.getId());
            LoggerService.debug("AllianceBattle.BatrefreshOnRemoveAttackingTroop SelfAttackingTroops remove troop. alliance={}, troopId={}", alliance.getId(),
                    troop.getId());
            allianceBattle.update();
        }
        refresh(mapNode);
    }

    private void refreshAttackAllianceBattle(WorldAlliance alliance, MapNode mapNode) {
        if (mapNode.isNpc1() || mapNode.isEmpty() || mapNode.isHalloweenNpc()) {
            return;
        }
        AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(alliance.getId());
        allianceBattle.removeAllMapNodeTroops(mapNode.getId());
        if (hasAttacking(mapNode)) {
            Map<Long, Long> attackTroops = getAttackingTroops(alliance, mapNode);
            if (attackTroops.size() > 0) {
                Map<Long, Long> defendTroops = new HashMap<Long, Long>(mapNode.getDefendTroops());
                for (long troopId : attackTroops.keySet()) {
                    allianceBattle.getSelfAttackingTroops().put(troopId, new Long[] { mapNode.getId(), attackTroops.get(troopId) });
                    LoggerService.debug("refreshAttackAllianceBattle SelfAttackingTroops add troop. alliance={}, troopId={}, mapNode={}", alliance.getId(),
                            troopId, mapNode.getId());
                }
                for (long troopId : defendTroops.keySet()) {
                    allianceBattle.getEnemyDefendingTroops().put(troopId, new Long[] { mapNode.getId(), defendTroops.get(troopId) });
                    LoggerService.debug("refreshAttackAllianceBattle EnemyDefendingTroops add troop. alliance={}, troopId={}, mapNode={}", alliance.getId(),
                            troopId, mapNode.getId());
                }
            }
        }
        allianceBattle.update();
    }

    public void updateAllianceBattleOnMapNodeDelete(MapNode mapNode) {
        if (mapNode.isNpc1() || mapNode.isEmpty() || mapNode.isHalloweenNpc()) {
            return;
        }
        WorldAlliance defenderAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(mapNode);
        if (defenderAlliance != null) {
            AllianceBattle defenderAllianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(defenderAlliance.getId());
            defenderAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            defenderAllianceBattle.update();
        }
        for (WorldAlliance attackAlliance : getAttackingAlliances(mapNode, false)) {
            AllianceBattle attackAllianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(attackAlliance.getId());
            attackAllianceBattle.removeAllMapNodeTroops(mapNode.getId());
            attackAllianceBattle.update();
        }
    }

    private static final List<MarchType> ignoreTypes = Lists.newArrayList(MarchType.spy, MarchType.transport, MarchType.challengeNpc4, MarchType.attackNpc6,
            MarchType.remKill, MarchType.attackPveChapter, MarchType.visitNpc, MarchType.unlockHighEnergeOre, MarchType.farmHighEnergeOre);

    private boolean isMarchTroopInIgnoreTypes(long troopId) {
        MarchType marchType = MarchingTroopManager.getInstance().getMarchTroopType(troopId);
        return ignoreTypes.contains(marchType);
    }

    private Map<Long, Long> getAttackingTroops(WorldAlliance alliance, MapNode mapNode) {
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
            WorldUser user = WorldUserManager.getInstance().getUserRead(entry.getValue());
            if (user.getAllianceId() == alliance.getId()) {
                if (isMarchTroopInIgnoreTypes(entry.getKey())) {
                    continue;
                }
                ret.put(entry.getKey(), entry.getValue());
            }
        }
        return ret;
    }

    private Map<Long, Long> getAllAttackingTroops(MapNode mapNode) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            Long marchUser = mapNode.getMarchingTroops().get(troopId);
            if (marchUser.equals(UserInfo.NPC_USER)) {
                ret.put(troopId, marchUser);
            } else {
                if (!isMarchTroopInIgnoreTypes(troopId) && BattleService.instance.isEnemy(marchUser, mapNode)) {
                    ret.put(troopId, marchUser);
                }
            }
        }
        ret.putAll(mapNode.getRallyingTroops());
        ret.putAll(mapNode.getWaitingAttackTroops());
        return ret;
    }

    public ViewAllianceBattleTroop createAllianceBattleView(long allianceId, long userId, long troopId) {
        if (!WorldUserManager.getInstance().exists(userId)) {
            LoggerService.debug("createAllianceBattleView can not find user!alliance={}, user={}, troop={}", allianceId, userId, troopId);
            return null;
        }
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
        if (troopInfo == null) {
            LoggerService.debug("createAllianceBattleView can not find troop!alliance={}, user={}, troop={}", allianceId, userId, troopId);
            return null;
        }
        ViewAllianceBattleTroop item = new ViewAllianceBattleTroop();
        UserInfo troopUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        item.id = troopId;
        item.fromX = MapNode.idToX(fromNode.getId());
        item.fromY = MapNode.idToY(fromNode.getId());
        item.fromNodeType = fromNode.getTypeId();
        item.toX = MapNode.idToX(toNode.getId());
        item.toY = MapNode.idToY(toNode.getId());
        item.toNodeType = toNode.getTypeId();
        item.toNodeLevel = toNode.getLevel();
        item.timeleft = troopInfo.getTimeLeft() / 1000;
        item.totalTime = troopInfo.getTotalTime() / 1000;
        item.status = troopInfo.getStatus().id();

        boolean isEmptyKingdomNode = toNode.getDefendTroops().isEmpty() && (toNode.isKingdomNode() || toNode.isKingdomTower() || toNode.isViceCityNode());
        if (troopInfo.isRallyTroop() && toNode.isCity() && userId == toNode.getUserId()) {//参与集结回自己家的部队
            item.isAttacker = false;
        } else {
            item.isAttacker = troopInfo.isRallyTroop() ? true : (BattleService.instance.isEnemy(troopInfo, toNode) || isEmptyKingdomNode);
        }
        item.arriveTime = troopInfo.getEndMarchTime();
        if (troopUser.getId() == UserInfo.NPC_USER) {
            item.user = ViewService.instance.createNpcView(troopUser.getId());
        } else {
            item.user = ViewService.instance.createUserInfoViewByOthers(troopUser.getId());
        }
        item.marchType = troopInfo.getMarchType();
        if (troopInfo.isRallyLeader() || troopInfo.isRallyPartner()) {
            item.rallyLeaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
        if (troopInfo.isRallyLeader()) {
            AllianceInfo troopAlliance = AllianceService.instance.getAllianceInfo(troopUser.getAllianceId());
            if (toNode.isArtifactBoss()) {
                item.maxRallyTroopCount = ArtifactBossActivityManager.instance.getMaxRallyTroopNum();
            } else if (toNode.isSummonMonster()) {
                item.maxRallyTroopCount = GlobalConf.instance.getSummonMonsterRallyMemberCount();
            } else {
                item.maxRallyTroopCount = AllianceRallyService.instance.getMaxRallyTroopCount(troopAlliance);
            }
            item.maxRallySoldierCount = AllianceRallyService.instance.getMaxRallySoldierCount(troopUser);
        }
        item.maxDefenceSoldierCount = TroopService.instance.getReforcementSoliderMaxCount(toNode, null);

        if (allianceId == troopUser.getAllianceId()) {
            item.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
            int warriorPower = WarriorConfManager.getInstance().getWarriorPower(troopInfo.getSoldiers(), userId, troopInfo.getFighterId());
            if (warriorPower > 0) {
                item.power = (long) warriorPower;
            }
        }
        if (item.isAttacker) {
            if (toNode.isAllianceNode()) {
                WorldAlliance targetAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(toNode);
                item.targetAlliance = ViewService.instance.createAllianceSimplestViewWithoutDB(targetAlliance);
            } else {
                item.targetUser = ViewService.instance.createUserInfoViewByOthers(toNode.getUserId());
            }
        }
        if (item.user != null && item.targetUser != null && GameUtility.equalsLong(item.user.id, item.targetUser.id)) {
            item = null;
            LoggerService.error("createAllianceBattleView error alliance:{},troopId:{} targetNodeType:{} march type: {}", allianceId, troopId,
                    toNode.getClass().toString(), troopInfo.getMarchType().toString());
            ScheduleEventManager.instance.submit(new ForceRemoveAllianceBattle(allianceId, troopId));
        }

        return item;
    }

    @Override
    protected AllianceBattle get(long id) {
        AllianceBattle allianceBattle = allianceBattles.get(id);
        if (allianceBattle == null) {
            synchronized (this) {
                allianceBattle = new AllianceBattle(id);
                allianceBattle.create();
            }
        }
        return allianceBattle;
    }

    @Override
    protected void add(AllianceBattle t) {
        allianceBattles.put(t.getId(), t);
        syncOperations(t);
    }

    @Override
    protected void update(AllianceBattle t) {
        t.getSource().copyFrom(t);
        syncOperations(t);
    }

    private void syncOperations(AllianceBattle t) {
        if (!Bootstrap.isStarted()) {
            return;
        }
        List<AllianceMember> list = AllianceService.instance.getAllianceMembers(t.getId());
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        for (AllianceMember member : list) {
            if (needSync(member.getUserId())) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(member.getUserId());
                if (wu.isLocalUser()) {
                    localWatchers.add(member.getUserId());
                } else {
                    if (wu.isOnline()) {
                        crossWatchers.add(member.getUserId());
                    }
                }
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
        if (localWatchers.size() > 0) {
            // if (localWatchers.size() > 0) {
            // for (long uid : localWatchers) {
            // for (ViewAllianceBattleTroop view : addViews) {
            // CommonResponse.addCreateView(uid, view);
            // }
            // for (long viewId : deleteViews) {
            //                        CommonResponse.addDeleteView(uid, ViewAllianceBattleTroop.class, viewId);
            // }
            // for (ViewAllianceBattleTroop view : updateViews) {
            // CommonResponse.addUpdateView(uid, view);
            // }
            // }
            // }
            BatchSyncAlliBattleEvent.delaySync(localWatchers, addViews, updateViews, deleteViews);
        }
        if (crossWatchers.size() > 0) {
            RPCCrossVoidResponse crossResp = new RPCCrossVoidResponse();
            crossResp.commonResponse.getCreate().allianceBattles = addViews;
            crossResp.commonResponse.getUpdate().allianceBattles = updateViews;
            crossResp.commonResponse.getDelete().allianceBattles = deleteViews;
            ViewService.instance.fillResponseMessage(crossResp);
            crossResp.users = crossWatchers;
            WorldMessageManager.instance.send(crossResp.users.get(0), crossResp);
        }
    }

    @Override
    protected void delete(AllianceBattle t) {
        allianceBattles.remove(t.getId());
    }

    public AllianceBattle getAllianceBattle(long id) {
        AllianceBattle battle = WorldEntityManager.instance.getEntity(AllianceBattle.class, id);
        if (battle == null) {
            return null;
        }
        return battle.begin(false);
    }

    public List<ViewAllianceBattleTroop> createAllianceBattleViewList(UserInfo user) {
        if (user.hasAlliance()) {
            AllianceBattle allianceBattle = this.getAllianceBattle(user.getAllianceId());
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

    public void withdrawUserRelatedAllianceBattleTroop(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser.hasAlliance()) {
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(worldUser.getAllianceId());
            if (allianceBattle != null) {
                Map<Long, Long> troopIds = allianceBattle.getAllTroopIds();
                for (long troopId : troopIds.keySet()) {
                    TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopIds.get(troopId), troopId);
                    if (troopInfo == null)
                        continue;
                    MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
                    MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
                    if (troopInfo.getStatus() == TroopStatus.marching && !TroopService.instance.isWithdraw(troopInfo)) {
                        Set<Long> memberSet = AllianceService.instance.getAllianceMemberIdList(worldUser.getAllianceId());
                        if (memberSet.contains(troopInfo.getUserId())) {
                            if (!memberSet.contains(toNode.getUserId())) {
                                if (fromNode.getUserId() == userId || troopInfo.getUserId() == userId) {
                                    throw RPCExceptions.error(RPCErrorType.ErrorAllianceMemberInBattle);
                                }
                            } else {
                                if (troopInfo.isRallyTroop() && (fromNode.getUserId() == userId || toNode.getUserId() == userId)) {
                                    TroopService.instance.withdraw(troopInfo);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void joinAlliance(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        CommonResponse.get(userId).getMessage().getCreate().allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(user);
    }

    public void leaveAlliance(long userId, long allianceId) {
        AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(allianceId);
        List<Long> troopIds = new ArrayList<Long>(allianceBattle.getAllTroopIds().keySet());
        CommonResponse.get(userId).getMessage().getDelete().allianceBattles = troopIds;
    }

    private void removeMapOperatorWithNode(MapOperator<Long, Long[]> mapOperator, long nodeId, String debugName, long allianceId) {
        Map<Long, Long[]> map = new HashMap<Long, Long[]>(mapOperator.getMap());
        for (Entry<Long, Long[]> entry : map.entrySet()) {
            if (entry.getValue()[0] == nodeId) {
                mapOperator.remove(entry.getKey());
                LoggerService.debug("removeAllianceBattleWithNode {} remove troop. alliance={}, troopId={}, node={}", debugName, allianceId, entry.getKey(),
                        nodeId);
            }
        }
    }

    public void removeAllianceBattleWithNode(long allianceId, long nodeId) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance != null) {
            AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(alliance.getId());
            removeMapOperatorWithNode(allianceBattle.getSelfDefendingTroops(), nodeId, "SelfDefendingTroops", allianceId);
            removeMapOperatorWithNode(allianceBattle.getEnemyAttackingTroops(), nodeId, "EnemyAttackingTroops", allianceId);
            allianceBattle.update();
        }
    }

    public static AllianceBattleManager getInstance() {
        return WorldEntityManager.instance.getProcessor(AllianceBattle.class);
    }

    private boolean needSync(long userId) {
        if (LegendWarService.instance.isUserJoinWar(userId) || SurvivalWarService.instance.isUserJoinWar(userId))
            return false;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user.getFromServerId() == ConstantConfig.server_id && user.isJumpedCrossWar()) {
            return false;
        }
        if (user.getFromServerId() != ConstantConfig.server_id && !user.isJumpedCrossWar()) {
            return false;
        }
        return true;
    }

}
