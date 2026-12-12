package com.camelgames.expeditionwarserver.service.items;

import com.camelgames.Assertion;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionRallyService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroopManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;

public class SpeedUpMarchItemProcessor {

    public static void speedUpMarch(long warId, long troopId, int gid, int level) {
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        float value = (float) Math.pow(1 - conf.getEffectValue1() / 1000.0f, 1);
        ExpeditionMarchingTroop marhcingTroop = ExpeditionMarchingTroopManager.getInstance(warId).getTroopRead(troopId);
        Assertion.notNull(marhcingTroop, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        Assertion.isTrue(canSpeedUp(troopInfo.getUserId(), troopId, warId), RPCErrorType.ErrorDataError, "cannot speed up");

        int timeLeft = (int) (troopInfo.getTimeLeft() * value);

        int marchTime = troopInfo.getMarchTime() - troopInfo.getTimeLeft() + timeLeft;

        ExpeditionTroopService.instance.speedUpTroop(troopInfo, timeLeft, marchTime);
    }

    private static boolean canSpeedUp(long userId, long troopId, long warId) {
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
        ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(warId).getTroopWrite(troopId);
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getToNodeId());
        if (troopInfo.getStatus() == TroopStatus.marching) {
            if (!marchingTroop.canSpeedUp()) { // 王城战第二阶段，防止过多的人狂按加速压秒导致卡顿
                return false;
            } else if (troopInfo.getTimeLeft() < 2000) {
                return false;
            } else if (troopInfo.getUserId() == userId) {
                if (troopInfo.isRallyPartnerInRallyMarching()) { // 集结行军过程中参与者不能给自己加速
                    return false;
                } else {
                    return true;
                }
            } else {
                // 给别人加速只有三种情况，
                // 1是参与者给集结行军的部队加速
                // 2是集结行军前集结中的玩家，给在路上的玩家加速
                // 3是支援被集结的玩家城市时，己到的玩家或被集结玩家给正在行军的部队加速
                if (troopInfo.isRallyLeader()) {
                    if (userId == troopInfo.getUserId()) {
                        return true;
                    } else {
                        return ExpeditionRallyService.instance.isUserPartner(userId, troopInfo);
                    }
                } else if (troopInfo.isRallyPartner()) {
                    ExpeditionWarTroop leaderTroop = ExpeditionRallyService.instance.getLeaderTroop(troopInfo);
                    if (leaderTroop == null || leaderTroop.getStatus() != TroopStatus.rallying) {
                        return false;
                    }
                    if (userId == leaderTroop.getUserId()) {
                        return true;
                    } else {
                        return ExpeditionRallyService.instance.isUserPartner(userId, leaderTroop);
                    }
                } else if (troopInfo.getMarchType() == MarchType.reinforce) {
                    if (ExpeditionRallyService.instance.isUnderRally(mapNode)) {
                        if (mapNode.getUserId() == userId || mapNode.getDefendTroops().values().contains(userId)) {
                            return true;
                        }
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

}
