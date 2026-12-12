package com.camelgames.expeditionwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.ExpeditionCommonResponse;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEventManager;
import com.camelgames.expeditionwarserver.schedule.ExpeditionStartRallyMarchEvent;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.world.ExpeditionAllianceBattleManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpeditionRallyService {

    public static ExpeditionRallyService instance;

    public GameStorageManager storageManager;

    public ExpeditionRallyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void startJoinRallyMarch(ExpeditionUserInfo user, List<Integer> list, Long fighterId, long destination, long rallyLeaderTroopId, float marchSpeed, int power, int troopPowerLimit,List<Integer> itemGids) {
        ExpeditionWarTroop leaderTroop = ExpeditionTroopService.instance.getTroopInfo(rallyLeaderTroopId);
        Assertion.notNull(leaderTroop, RPCErrorType.ErrorDataError, "rally troop %d not exists", rallyLeaderTroopId);

        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        ExpeditionMapNode targetNode = ExpeditionMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(destination);
        if (!targetNode.isCity()) {
            throw RPCExceptions.unknow();
        }
        checkJoinRally(user, soldiers, leaderTroop);
        ExpeditionMapNode destNode = ExpeditionMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(leaderTroop.getRallyNodeId());
        Assertion.isFalse(destNode.isExpeditionMine(), RPCErrorType.ErrorDataError, "mine not allowed to be rally");
        if (destNode.isCity() || destNode.isExpeditionBaseTower() || destNode.isExpeditionBuffTower() || destNode.isExpeditionWatchTower()) {
            ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(user.getId());
            ExpeditionMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(army.getNodeId()).removeProtect();
        }
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.startMarch(user, soldiers, fighterId, destination, MarchType.joinRally, null, marchSpeed, power, troopPowerLimit,itemGids);
        troopInfo.setLeaderRallyTroopId(leaderTroop.getId());
        troopInfo.setLeaderRallyUserId(leaderTroop.getUserId());
        troopInfo.setRallyNodeId(leaderTroop.getRallyNodeId());
        leaderTroop.addRallyPartner(troopInfo.getId(), troopInfo.getUserId());
        ExpeditionTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
        ExpeditionTroopService.instance.update(troopInfo);
        ExpeditionTroopService.instance.update(leaderTroop);
    }

    public void joinRally(ExpeditionWarTroop troopInfo) {
        ExpeditionWarTroop leaderTroop = this.getLeaderTroop(troopInfo);
        if (leaderTroop == null || leaderTroop.getStatus() != TroopStatus.rallying) {
            ExpeditionTroopService.instance.withdraw(troopInfo);
        } else {
            troopInfo.setStartMarchTime(leaderTroop.getStartMarchTime());
            ExpeditionTroopService.instance.update(troopInfo);
            ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.rallying);

            ExpeditionTroopService.instance.removeMarchingTroop(troopInfo);
            ExpeditionTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
            ExpeditionCommonResponse.addCreateView(troopInfo.getUserId(), ExpeditionViewService.instance.createRallyTroopView(leaderTroop));
        }
    }

    public void checkJoinRally(ExpeditionUserInfo user, Map<Integer, Integer> soldiers, ExpeditionWarTroop leaderTroop) {
        for (ExpeditionWarTroop troop : ExpeditionTroopService.instance.getTroopInfoList(user.getId())) {
            if (troop.isRallyTroop() && troop.getLeaderRallyTroopId() == leaderTroop.getId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        if (leaderTroop == null || leaderTroop.getMarchType() != MarchType.rally || leaderTroop.getStatus() != TroopStatus.rallying) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (ExpeditionBattleService.instance.isEnemy(user.getId(), leaderTroop.getUserId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        WorldExpeditionUser lu = WorldExpeditionUserManager.getInstance().getUserRead(user.getId());
        if (ExpeditionRallyService.instance.getPartnerTroops(leaderTroop).size() + 1 >= lu.getMaxRallyTroop()) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallyTroopFull);
        }
        ExpeditionUserInfo troopUser = ExpeditionService.instance.findExpeditionUser(leaderTroop.getUserId());
        int joinCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (joinCount + this.getRallySoldierCount(leaderTroop) > getMaxRallySoldierCount(troopUser.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallySoldierFull);
        }
    }

    public int getRallySoldierCount(ExpeditionWarTroop leaderTroop) {
        Map<Integer, Integer> soldiers = leaderTroop.getSoldiers();
        for (ExpeditionWarTroop troopInfo : ExpeditionRallyService.instance.getPartnerTroops(leaderTroop)) {
            soldiers = GameUtility.add(soldiers, troopInfo.getSoldiers());
        }
        return WarriorConfManager.getInstance().getSoldierCount(soldiers);
    }

    public void startRally(ExpeditionUserInfo user, List<Integer> list, Long fighterId, long destination, Integer rallyDuration, float marchSpeed, int power, int troopPowerLimit,List<Integer> itemGids) {
        // 检查是否向同一个目标发起了多次集结
        ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(user.getId());
        boolean multiRally = false;
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);

        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(user.getId());
        for (ExpeditionWarTroop troop : troops) {
            if (!ExpeditionTroopService.instance.isWithdraw(troop) && troop.getMarchType() == MarchType.rally && troop.getToNodeId() == destination) {
                multiRally = true;
            }
        }

        ExpeditionMapNode destNode = ExpeditionMapNodeManager.getInstance(army.getWarId()).getMapNodeRead(destination);
        Assertion.isFalse(multiRally, RPCErrorType.ErrorRallyMultiTimesToOneNode, "user %d multi rally to node %d", user.getId(), destination);
        Assertion.isFalse(destNode.isExpeditionMine(), RPCErrorType.ErrorDataError, "mine not allowed to be rally");
        int joinCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (joinCount > getMaxRallySoldierCount(user.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallySoldierFull);
        }
        if (destNode.isCity() || destNode.isExpeditionBaseTower() || destNode.isExpeditionBuffTower() || destNode.isExpeditionWatchTower()) {
            ExpeditionMapNodeManager.getInstance(army.getWarId()).getMapNodeRead(army.getNodeId()).removeProtect();
            ExpeditionOfflineMsgService.instance.pushOffline(destNode.getUserId(), NoticeType.AttackBegin, destNode.getTypeId());
        }

        ExpeditionWarTroop troopInfo = ExpeditionArmyService.instance.createTroop(user, soldiers, fighterId, marchSpeed, power, troopPowerLimit,itemGids);
        troopInfo.setMarchType(MarchType.rally);
        troopInfo.setToNodeId(destination);
        troopInfo.setRallyNodeId(destination);
        troopInfo.setFromNodeId(army.getNodeId());
        troopInfo.setStartRallyTime(Time.nowLong());
        troopInfo.setStartMarchTime(troopInfo.getStartRallyTime() + GlobalConf.instance.getRallyDurations()[rallyDuration]);
        troopInfo.setLeaderRallyTroopId(troopInfo.getId());
        ExpeditionTroopService.instance.update(troopInfo);
        ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.rallying);

        ExpeditionTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
        ExpeditionStartRallyMarchEvent event = new ExpeditionStartRallyMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getFromNodeId(), GlobalConf.instance
                .getRallyDurations()[rallyDuration], army.getWarId());
        ExpeditionScheduleEventManager.instance.submit(event);
    }

    public void startRallyMarch(ExpeditionWarTroop leaderTroop) {
        for (ExpeditionWarTroop troopInfo : ExpeditionRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (troopInfo.getStatus() != TroopStatus.rallying) {
                this.removeRallyPartner(troopInfo);
            }
        }
        ExpeditionTroopService.instance.startMarch(leaderTroop, leaderTroop.getFromNodeId(), leaderTroop.getToNodeId(), leaderTroop.getMarchType(), null);
    }

    public int getMaxRallySoldierCount(long userId) {
        WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        return wu == null ? 0 : wu.getMaxRallySolider();
    }

    public void dismissRally(long userId, long troopId) {
        ExpeditionWarTroop leaderTroop = ExpeditionTroopService.instance.getTroopInfo(troopId);

        Assertion.notNull(leaderTroop, RPCErrorType.ErrorDataError, "troop %d not exists", troopId);
        Assertion.isTrue(leaderTroop.getMarchType() == MarchType.rally, "troop march type must be rally");
        Assertion.isTrue(leaderTroop.getStatus() == TroopStatus.rallying, "troop status must be rallying");
        Assertion.isTrue(leaderTroop.isRallyLeader() && leaderTroop.getUserId() == userId,RPCErrorType.ErrorFrequentOperation, "user %d cann't withdraw troop %d", userId, leaderTroop.getId());

        ExpeditionTroopService.instance.withdrawAllAttackingRallyPartnerTroops(leaderTroop);
        removeRallyLeader(leaderTroop);
        ExpeditionTroopService.instance.safeRemove(leaderTroop);
    }

    public void removeRallyLeader(ExpeditionWarTroop leaderTroop) {
        List<ExpeditionWarTroop> troops = ExpeditionRallyService.instance.getPartnerTroops(leaderTroop);
        for (ExpeditionWarTroop rallyTroop : troops) {
            ExpeditionTroopService.instance.returnStamina(rallyTroop);
            ExpeditionTroopService.instance.removeRallyTroopInNode(rallyTroop);
        }
        ExpeditionTroopService.instance.removeRallyTroopInNode(leaderTroop);
        leaderTroop.setLeaderRallyTroopId(ExpeditionWarTroop.NO_TROOP);
        ExpeditionTroopService.instance.returnStamina(leaderTroop);
        ExpeditionTroopService.instance.update(leaderTroop);
        ExpeditionAllianceBattleManager.getInstance(leaderTroop.getWarId()).refreshOnRemoveAttackingTroop(leaderTroop);
    }

    public void removeRallyPartner(ExpeditionWarTroop partnerTroop) {
        ExpeditionTroopService.instance.removeRallyTroopInNode(partnerTroop);
        ExpeditionWarTroop leaderTroop = getLeaderTroop(partnerTroop);
        if (leaderTroop != null) {
            leaderTroop.removeRallyPartner(partnerTroop.getId());
            ExpeditionTroopService.instance.update(leaderTroop);
            if (!(partnerTroop.getStatus() == TroopStatus.marching && leaderTroop.getStatus() == TroopStatus.rallying)) {
                ExpeditionCommonResponse.addDeleteView(partnerTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
            }
        }
        partnerTroop.setLeaderRallyTroopId(ExpeditionWarTroop.NO_TROOP);
        ExpeditionTroopService.instance.update(partnerTroop);
        ExpeditionAllianceBattleManager.getInstance(partnerTroop.getWarId()).refreshOnRemoveAttackingTroop(partnerTroop);
    }

    public boolean isUserPartner(long userId, ExpeditionWarTroop leaderTroop) {
        for (ExpeditionWarTroop troop : ExpeditionRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }

    public boolean isUnderRally(ExpeditionMapNode mapNode) {
        for (ExpeditionWarTroop troop : ExpeditionTroopService.instance.getMarchingTroopList(mapNode.getId(), mapNode.getWarId())) {
            if (ExpeditionBattleService.instance.isEnemy(troop, mapNode) && troop.isRallyLeader()) {
                return true;
            }
        }
        return false;
    }

    public List<ExpeditionWarTroop> getPartnerTroops(ExpeditionWarTroop leaderTroop) {
        if (!leaderTroop.isRallyLeader()) {
            throw RPCExceptions.unknow();
        }
        List<ExpeditionWarTroop> troops = new ArrayList<ExpeditionWarTroop>();
        Map<Long, Long> rallyPartners = new LinkedHashMap<Long, Long>(leaderTroop.getRallyPartners());
        for (long troopId : rallyPartners.keySet()) {
            long userId = rallyPartners.get(troopId);
            ExpeditionWarTroop partnerTroop = ExpeditionTroopService.instance.getTroopInfo(troopId);
            if (partnerTroop != null) {
                if (ExpeditionBattleService.instance.isEnemy(partnerTroop.getUserId(), leaderTroop.getUserId())) {
                    LoggerService.error("rally partner user {} {} is not in alliance of leader {}", partnerTroop.getUserId(), partnerTroop.getId(), leaderTroop.getUserId());
                    continue;
                }
                troops.add(partnerTroop);
            } else {
                LoggerService.error("miss partner troop {} in rally troop {}", troopId, leaderTroop.getId());
            }
        }
        return troops;
    }

    public ExpeditionWarTroop getLeaderTroop(ExpeditionWarTroop partnerTroop) {
        if (!partnerTroop.isRallyPartner()) {
            throw RPCExceptions.unknow();
        }
        ExpeditionWarTroop leaderTroop = ExpeditionTroopService.instance.getTroopInfo(partnerTroop.getLeaderRallyTroopId());
        return leaderTroop;
    }

    public void rallyReinforce(ExpeditionWarTroop leaderTroop) {
        List<ExpeditionWarTroop> partnerTroops = ExpeditionRallyService.instance.getPartnerTroops(leaderTroop);
        for (ExpeditionWarTroop partnerTroop : partnerTroops) {
            this.removeRallyPartner(partnerTroop);
            ExpeditionCommonResponse.addDeleteView(partnerTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
        }
        this.removeRallyLeader(leaderTroop);
        ExpeditionTroopService.instance.enterReinforceNode(leaderTroop);
        for (ExpeditionWarTroop partnerTroop : partnerTroops) {
            ExpeditionTroopService.instance.enterReinforceNode(partnerTroop);
        }

//        ExpeditionCommonResponse.addDeleteView(leaderTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
    }

}
