package com.camelgames.survialwarserver.service.items;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroop;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroopManager;

public class SpeedUpMarchItemProcessor {

    public static void speedUpMarch(long warId, long troopId, int gid, int level) {
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        float value = (float) Math.pow(1 - conf.getEffectValue1() / 1000.0f, 1);
        SurvivalMarchingTroop marhcingTroop = SurvivalMarchingTroopManager.getInstance(warId).getTroopRead(troopId);
        Assertion.notNull(marhcingTroop, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);
        Assertion.isTrue(canSpeedUp(troopInfo.getUserId(), troopId, warId), RPCErrorType.ErrorDataError, "cannot speed up");

        int timeLeft = (int) (troopInfo.getTimeLeft() * value);

        int marchTime = troopInfo.getMarchTime() - troopInfo.getTimeLeft() + timeLeft;

        SurvivalTroopService.instance.speedUpTroop(troopInfo, timeLeft, marchTime);
    }

    private static boolean canSpeedUp(long userId, long troopId, long warId) {
        SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
        SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(warId).getTroopWrite(troopId);
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getToNodeId());
        if (troopInfo.getStatus() == TroopStatus.marching) {
            if (!marchingTroop.canSpeedUp()) { // 防止过多的人狂按加速压秒导致卡顿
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
            	return false;
            }
        } else {
            return false;
        }
    }

}
