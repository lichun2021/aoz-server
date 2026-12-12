package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

/**
 * 判断条件:
 * 
 * 1. A在打B,侦查的路上,A(含有敌意的行为)不能开罩和迷雾
 * 
 * 2. A在战斗的过程中, 不能开罩
 */
public final class ProtectProcessor extends AbsCityBuffCoverProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        MapNodeManager.getInstance().lockUser(userId);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war, not allowed to use shield or fog", userId);
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(userId), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", userId);
        Assertion.isFalse(AccountService.instance.inNoviceProtect(userId), RPCErrorType.ErrorInNoviceProtect, "user %d in novice protect", userId);
        Assertion.isFalse(KingdomWarService.instance.isInCrownFight(userId), RPCErrorType.ErrorUserJoinKingdomWar, "user %d has troop join kingdom war, cannot open proted", userId);
        Assertion.isTrue(TroopService.instance.canUseShield(userId), RPCErrorType.ErrorDataError, "user %d has attack troop outside", userId);

        /**
         * 1. 当客户端使用保护罩道具的时候，如果客户端检测到本地当前有保护罩，那么需要在协议RPCUseItem.Request的参数extData中传数据，数值是 extData="override"
         * 2. 服务器在ProtectProcessor做判断，如果玩家当前有保护罩，并且保护罩时间>10分钟，抛error2208
         */
        if (params != null && params.length > 0) {
            String clientStr = String.valueOf(params[0]);
            boolean isUserCommandRecover = "override".equals(clientStr);

            CityBuff cityBuff = CityBuffService.instance.findBuff(userId, GlobalType.get(gid));
            boolean smallThanTenMinutes = cityBuff == null ? true : cityBuff.getExpireTime() - Time.nowLong() < Time.Minute * 10;

            Assertion.isTrue(isUserCommandRecover || smallThanTenMinutes, RPCErrorType.ErrorFrequentOperation,
                    "user %d has no param or expire time is too long, cannot open proted", userId);
        }

        super.doUse(userId, gid, level, count, params);

        AccountService.instance.removeNoviceProtect(userId, false);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemProtect;
    }
}
