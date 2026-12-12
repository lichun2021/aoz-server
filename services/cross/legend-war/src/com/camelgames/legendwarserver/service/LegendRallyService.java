package com.camelgames.legendwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.LegendCommonResponse;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.schedule.LegendStartRallyMarchEvent;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendAllianceBattleManager;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LegendRallyService {

    public static LegendRallyService instance;

    public GameStorageManager storageManager;

    public LegendRallyService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void startJoinRallyMarch(LegendUserInfo user, List<Integer> list, Long fighterId, long destination, long rallyLeaderTroopId, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        LegendWarTroop leaderTroop = LegendTroopService.instance.getTroopInfo(rallyLeaderTroopId);
        Assertion.notNull(leaderTroop, RPCErrorType.ErrorDataError, "rally troop %d not exists", rallyLeaderTroopId);

        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        LegendMapNode targetNode = LegendMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(destination);
        if (!targetNode.isCity()) {
            throw RPCExceptions.unknow();
        }
        checkJoinRally(user, soldiers, leaderTroop);
        LegendMapNode destNode = LegendMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(leaderTroop.getRallyNodeId());

        if (destNode.isCity() || destNode.isNpc9()) {
            LegendWarNodeCity army = LegendCityNodeService.instance.getCity(user.getId());
            if(army == null) {
            	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
            }
            LegendMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(army.getNodeId()).removeProtect();
        }
        LegendWarTroop troopInfo = LegendTroopService.instance.startMarch(user, soldiers, fighterId, destination, MarchType.joinRally, null, marchSpeed, marchPveRate, power, troopPowerLimit);
        troopInfo.setLeaderRallyTroopId(leaderTroop.getId());
        troopInfo.setLeaderRallyUserId(leaderTroop.getUserId());
        troopInfo.setRallyNodeId(leaderTroop.getRallyNodeId());
        leaderTroop.addRallyPartner(troopInfo.getId(), troopInfo.getUserId());
        LegendTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
        LegendTroopService.instance.update(troopInfo);
        LegendTroopService.instance.update(leaderTroop);
    }

    public void joinRally(LegendWarTroop troopInfo) {
        LegendWarTroop leaderTroop = this.getLeaderTroop(troopInfo);
        if (leaderTroop == null || leaderTroop.getStatus() != TroopStatus.rallying) {
            LegendTroopService.instance.withdraw(troopInfo);
        } else {
            troopInfo.setStartMarchTime(leaderTroop.getStartMarchTime());
            LegendTroopService.instance.update(troopInfo);
            LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.rallying);

            LegendTroopService.instance.removeMarchingTroop(troopInfo);
            LegendTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
            LegendCommonResponse.addCreateView(troopInfo.getUserId(), LegendViewService.instance.createRallyTroopView(leaderTroop));
        }
    }

    public void checkJoinRally(LegendUserInfo user, Map<Integer, Integer> soldiers, LegendWarTroop leaderTroop) {
        for (LegendWarTroop troop : LegendTroopService.instance.getTroopInfoList(user.getId())) {
            if (troop.isRallyTroop() && troop.getLeaderRallyTroopId() == leaderTroop.getId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        if (leaderTroop == null || leaderTroop.getMarchType() != MarchType.rally || leaderTroop.getStatus() != TroopStatus.rallying) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (LegendBattleService.instance.isEnemy(user.getId(), leaderTroop.getUserId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        WorldLegendUser lu = WorldLegendUserManager.getInstance().getUserRead(user.getId());
        if (LegendRallyService.instance.getPartnerTroops(leaderTroop).size() + 1 >= lu.getMaxRallyTroop()) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallyTroopFull);
        }
        LegendUserInfo troopUser = LegendService.instance.findLegendUser(leaderTroop.getUserId());
        int joinCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (joinCount + this.getRallySoldierCount(leaderTroop) > getMaxRallySoldierCount(troopUser.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallySoldierFull);
        }
    }

    public int getRallySoldierCount(LegendWarTroop leaderTroop) {
        Map<Integer, Integer> soldiers = leaderTroop.getSoldiers();
        for (LegendWarTroop troopInfo : LegendRallyService.instance.getPartnerTroops(leaderTroop)) {
            soldiers = GameUtility.add(soldiers, troopInfo.getSoldiers());
        }
        return WarriorConfManager.getInstance().getSoldierCount(soldiers);
    }

    public void startRally(LegendUserInfo user, List<Integer> list, Long fighterId, long destination, Integer rallyDuration, float marchSpeed, float marchPveRate, int power, int troopPowerLimit) {
        // 检查是否向同一个目标发起了多次集结
        LegendWarNodeCity army = LegendCityNodeService.instance.getCity(user.getId());
        if(army == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",user.getId());
        }
        boolean multiRally = false;
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);

        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoList(user.getId());
        for (LegendWarTroop troop : troops) {
            if (!LegendTroopService.instance.isWithdraw(troop) && troop.getMarchType() == MarchType.rally && troop.getToNodeId() == destination) {
                multiRally = true;
            }
        }

        LegendMapNode destNode = LegendMapNodeManager.getInstance(army.getWarId()).getMapNodeRead(destination);
        Assertion.isFalse(multiRally, RPCErrorType.ErrorRallyMultiTimesToOneNode, "user %d multi rally to node %d", user.getId(), destination);

        int joinCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (joinCount > getMaxRallySoldierCount(user.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallySoldierFull);
        }
        Assertion.isFalse(destNode.isEmpty() || destNode.isBlock(), RPCErrorType.ErrorDataError, "user %d rally dest node is empty", user.getId());
        if (destNode.isCity() || destNode.isNpc9()) {
            LegendMapNodeManager.getInstance(army.getWarId()).getMapNodeRead(army.getNodeId()).removeProtect();
            LegendOfflineMsgService.instance.pushOffline(destNode.getUserId(), NoticeType.AttackBegin, destNode.getTypeId());
        }

        LegendWarTroop troopInfo = LegendArmyService.instance.createTroop(user, soldiers, fighterId, marchSpeed, marchPveRate, power, troopPowerLimit);
        troopInfo.setMarchType(MarchType.rally);
        troopInfo.setToNodeId(destination);
        troopInfo.setRallyNodeId(destination);
        troopInfo.setFromNodeId(army.getNodeId());
        troopInfo.setStartRallyTime(Time.nowLong());
        troopInfo.setStartMarchTime(troopInfo.getStartRallyTime() + GlobalConf.instance.getRallyDurations()[rallyDuration]);
        troopInfo.setLeaderRallyTroopId(troopInfo.getId());
        LegendTroopService.instance.update(troopInfo);
        LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.rallying);

        LegendTroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
        LegendStartRallyMarchEvent event = new LegendStartRallyMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getFromNodeId(), GlobalConf.instance.getRallyDurations()[rallyDuration],
                army.getWarId());
        LegendScheduleEventManager.instance.submit(event);
    }

    public void startRallyMarch(LegendWarTroop leaderTroop) {
        for (LegendWarTroop troopInfo : LegendRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (troopInfo.getStatus() != TroopStatus.rallying) {
                this.removeRallyPartner(troopInfo);
            }
        }
        LegendTroopService.instance.startMarch(leaderTroop, leaderTroop.getFromNodeId(), leaderTroop.getToNodeId(), leaderTroop.getMarchType(), null);
    }

    public int getMaxRallySoldierCount(long userId) {
        WorldLegendUser wu = WorldLegendUserManager.getInstance().getUserRead(userId);
        return wu == null ? 0 : wu.getMaxRallySolider();
    }

    public void dismissRally(long userId, long troopId) {
        LegendWarTroop leaderTroop = LegendTroopService.instance.getTroopInfo(troopId);

        Assertion.notNull(leaderTroop, RPCErrorType.ErrorDataError, "troop %d not exists", troopId);
        Assertion.isTrue(leaderTroop.getMarchType() == MarchType.rally, "troop march type must be rally");
        Assertion.isTrue(leaderTroop.getStatus() == TroopStatus.rallying, "troop status must be rallying");
        Assertion.isTrue(leaderTroop.isRallyLeader() && leaderTroop.getUserId() == userId,RPCErrorType.ErrorFrequentOperation, "user %d cann't withdraw troop %d", userId, leaderTroop.getId());

        LegendTroopService.instance.withdrawAllAttackingRallyPartnerTroops(leaderTroop);
        removeRallyLeader(leaderTroop);
        LegendTroopService.instance.safeRemove(leaderTroop);
    }

    public void removeRallyLeader(LegendWarTroop leaderTroop) {
        List<LegendWarTroop> troops = LegendRallyService.instance.getPartnerTroops(leaderTroop);
        for (LegendWarTroop rallyTroop : troops) {
            LegendTroopService.instance.returnStamina(rallyTroop);
            LegendTroopService.instance.removeRallyTroopInNode(rallyTroop);
        }
        LegendTroopService.instance.removeRallyTroopInNode(leaderTroop);
        leaderTroop.setLeaderRallyTroopId(LegendWarTroop.NO_TROOP);
        LegendTroopService.instance.returnStamina(leaderTroop);
        LegendTroopService.instance.update(leaderTroop);
        LegendAllianceBattleManager.getInstance(leaderTroop.getWarId()).refreshOnRemoveAttackingTroop(leaderTroop);
    }

    public void removeRallyPartner(LegendWarTroop partnerTroop) {
        LegendTroopService.instance.removeRallyTroopInNode(partnerTroop);
        LegendWarTroop leaderTroop = getLeaderTroop(partnerTroop);
        if (leaderTroop != null) {
            leaderTroop.removeRallyPartner(partnerTroop.getId());
            LegendTroopService.instance.update(leaderTroop);
            if (!(partnerTroop.getStatus() == TroopStatus.marching && leaderTroop.getStatus() == TroopStatus.rallying)) {
                LegendCommonResponse.addDeleteView(partnerTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
            }
        }
        partnerTroop.setLeaderRallyTroopId(LegendWarTroop.NO_TROOP);
        LegendTroopService.instance.update(partnerTroop);
        LegendAllianceBattleManager.getInstance(partnerTroop.getWarId()).refreshOnRemoveAttackingTroop(partnerTroop);
    }

    public boolean isUserPartner(long userId, LegendWarTroop leaderTroop) {
        for (LegendWarTroop troop : LegendRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }

    public boolean isUnderRally(LegendMapNode mapNode) {
        for (LegendWarTroop troop : LegendTroopService.instance.getMarchingTroopList(mapNode.getId(), mapNode.getWarId())) {
            if (LegendBattleService.instance.isEnemy(troop, mapNode) && troop.isRallyLeader()) {
                return true;
            }
        }
        return false;
    }

    public List<LegendWarTroop> getPartnerTroops(LegendWarTroop leaderTroop) {
        if (!leaderTroop.isRallyLeader()) {
            throw RPCExceptions.unknow();
        }
        List<LegendWarTroop> troops = new ArrayList<LegendWarTroop>();
        Map<Long, Long> rallyPartners = new LinkedHashMap<Long, Long>(leaderTroop.getRallyPartners());
        for (long troopId : rallyPartners.keySet()) {
            long userId = rallyPartners.get(troopId);
            LegendWarTroop partnerTroop = LegendTroopService.instance.getTroopInfo(troopId);
            if (partnerTroop != null) {
                if (LegendBattleService.instance.isEnemy(partnerTroop.getUserId(), leaderTroop.getUserId())) {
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

    public LegendWarTroop getLeaderTroop(LegendWarTroop partnerTroop) {
        if (!partnerTroop.isRallyPartner()) {
            throw RPCExceptions.unknow();
        }
        LegendWarTroop leaderTroop = LegendTroopService.instance.getTroopInfo(partnerTroop.getLeaderRallyTroopId());
        return leaderTroop;
    }

    public void rallyReinforce(LegendWarTroop leaderTroop) {
        List<LegendWarTroop> partnerTroops = LegendRallyService.instance.getPartnerTroops(leaderTroop);
        for (LegendWarTroop partnerTroop : partnerTroops) {
            this.removeRallyPartner(partnerTroop);
            LegendCommonResponse.addDeleteView(partnerTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
        }
        this.removeRallyLeader(leaderTroop);
        LegendTroopService.instance.enterReinforceNode(leaderTroop);
        for (LegendWarTroop partnerTroop : partnerTroops) {
            LegendTroopService.instance.enterReinforceNode(partnerTroop);
        }

        LegendCommonResponse.addDeleteView(leaderTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
    }

}
