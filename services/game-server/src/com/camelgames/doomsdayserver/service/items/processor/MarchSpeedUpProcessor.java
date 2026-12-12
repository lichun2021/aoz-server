package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.rpc.RPCErrorType;

/**
 * 行军加速
 */
public final class MarchSpeedUpProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        float value = (float) Math.pow(1 - conf.getEffectValue1() / 1000.0f, count);
        long troopId = Long.valueOf(params[0].toString());
        MarchingTroop marhcingTroop = MarchingTroopManager.getInstance().getTroopRead(troopId);
        Assertion.notNull(marhcingTroop, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(marhcingTroop.getUserId(), troopId);
        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        Assertion.isTrue(canSpeedUp(userId, troopId), RPCErrorType.ErrorDataError, "cannot speed up");

        int timeLeft = (int) (troopInfo.getTimeLeft() * value);

        int marchTime = troopInfo.getMarchTime() - troopInfo.getTimeLeft() + timeLeft;

        TroopService.instance.speedUpTroop(troopInfo, timeLeft, marchTime);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null) {
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.MarchSpeedUp, 1);
        }
        AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.useFleetSpeedUp.id(), count);
        EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.useFleetSpeedUp, count);
        return null;
    }

    private boolean canSpeedUp(long userId, long troopId) {
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
        MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopWrite(troopId);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        if (troopInfo.getStatus() == TroopStatus.marching) {
            if (!marchingTroop.canSpeedUp() && mapNode.isAllianceCity()) { // 王城战第二阶段，防止过多的人狂按加速压秒导致卡顿
                return false;
            } else if (troopInfo.getTimeLeft() < 2000) {
                return false;
            } else if (troopInfo.getUserId() == userId) {
                // 集结行军过程中参与者不能给自己加速
                return !troopInfo.isRallyPartnerInRallyMarching();
            } else {
                // 给别人加速只有三种情况，
                // 1是参与者给集结行军的部队加速
                // 2是集结行军前集结中的玩家，给在路上的玩家加速
                // 3是支援被集结的玩家城市时，己到的玩家或被集结玩家给正在行军的部队加速
                if (troopInfo.isRallyLeader()) {
                    if (userId == troopInfo.getUserId()) {
                        return true;
                    } else {
                        return AllianceRallyService.instance.isUserPartner(userId, troopInfo);
                    }
                } else if (troopInfo.isRallyPartner()) {
                    TroopInfo leaderTroop = AllianceRallyService.instance.getLeaderTroop(troopInfo);
                    if (leaderTroop == null || leaderTroop.getStatus() != TroopStatus.rallying) {
                        return false;
                    }
                    if (userId == leaderTroop.getUserId()) {
                        return true;
                    } else {
                        return AllianceRallyService.instance.isUserPartner(userId, leaderTroop);
                    }
                } else if (troopInfo.getMarchType() == MarchType.reinforce) {
                    if (AllianceRallyService.instance.isUnderRally(mapNode)) {
                        return mapNode.getUserId() == userId || mapNode.getDefendTroops().containsValue(userId);
                    }
                    return false;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemMarchSpeepUp;
    }

}
