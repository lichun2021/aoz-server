package com.camelgames.doomsdayserver.service.items.processor.citymove;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

public class MoveCityRandomProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");

        UserInfo user = AccountService.instance.getUserInfo(userId);
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (CrossKingdomWarService.instance.isWarInFightTime()) { // 进攻方参加跨服王战的玩家,不能使用随迁道具,防守方玩家可以使用
            CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
            if (!war.isDefSvrInWar()) {
                Assertion.isFalse(worldUser.isJoinCrossWar(), RPCErrorType.ErrorCrossKingdomWarMoveCtiy, "user %d is joining cross kingdom war", userId);
            }
        }
        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d has troop in battle, not allowed to recall", user.getId());
        TroopService.instance.safeRemoveTroops(user.getId());

        WorldMapManager.instance.moveTo(user, CityMoveType.RandomMove, null);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemMoveCityRandom;
    }

}
