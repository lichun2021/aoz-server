package com.camelgames.royalwarserver.service.items;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.RoyalMarchingTroop;
import com.camelgames.royalwarserver.world.RoyalMarchingTroopManager;
import com.camelgames.rpc.RPCErrorType;

public class SpeedUpMarchItemProcessor {

    public static void speedUpMarch(long warId, int battleField, long troopId, int gid, int level) {
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        float value = (float) Math.pow(1 - conf.getEffectValue1() / 1000.0f, 1);
        RoyalMarchingTroop marhcingTroop = RoyalMarchingTroopManager.getInstance(warId,battleField).getTroopRead(troopId);
        Assertion.notNull(marhcingTroop, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        Assertion.isTrue(canSpeedUp(troopInfo.getUserId(), troopId, warId, battleField), RPCErrorType.ErrorDataError, "cannot speed up");

        int timeLeft = (int) (troopInfo.getTimeLeft() * value);

        int marchTime = troopInfo.getMarchTime() - troopInfo.getTimeLeft() + timeLeft;

        RoyalTroopService.instance.speedUpTroop(troopInfo, timeLeft, marchTime);
    }

    private static boolean canSpeedUp(long userId, long troopId, long warId, int battleField) {
        RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
        RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(warId,battleField).getTroopWrite(troopId);
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(warId,battleField).getMapNodeRead(troopInfo.getToNodeId());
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
//                if (troopInfo.isRallyLeader()) {
//                    if (userId == troopInfo.getUserId()) {
//                        return true;
//                    } else {
//                        return RoyalRallyService.instance.isUserPartner(userId, troopInfo);
//                    }
//                } else if (troopInfo.isRallyPartner()) {
//                    RoyalWarTroop leaderTroop = RoyalRallyService.instance.getLeaderTroop(troopInfo);
//                    if (leaderTroop == null || leaderTroop.getStatus() != TroopStatus.rallying) {
//                        return false;
//                    }
//                    if (userId == leaderTroop.getUserId()) {
//                        return true;
//                    } else {
//                        return RoyalRallyService.instance.isUserPartner(userId, leaderTroop);
//                    }
//                } else if (troopInfo.getMarchType() == MarchType.reinforce) {
//                    if (RoyalRallyService.instance.isUnderRally(mapNode)) {
//                        if (mapNode.getUserId() == userId || mapNode.getDefendTroops().values().contains(userId)) {
//                            return true;
//                        }
//                    }
//                    return false;
//                } else {
//                    return false;
//                }
            	return false;
            }
        } else {
            return false;
        }
    }

}
