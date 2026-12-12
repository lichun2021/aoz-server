package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.rpc.RPCErrorType;

public final class RallyRecallProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");

        UserInfo user = AccountService.instance.getUserInfo(userId);
        long troopId = Long.valueOf(params[0].toString());
        MarchingTroop marhcingTroop = MarchingTroopManager.getInstance().getTroopRead(troopId);
        Assertion.notNull(marhcingTroop, RPCErrorType.ErrorDataError, "troop %d is not exist", troopId);

        TroopInfo leaderTroop = TroopService.instance.getTroopInfo(marhcingTroop.getUserId(), troopId);
        Assertion.isTrue(leaderTroop.getMarchType() == MarchType.rally, "troop march type must be rally");
        Assertion.isTrue(leaderTroop.getStatus() == TroopStatus.marching, "troop status must be marching");
        Assertion.isTrue(leaderTroop.isRallyLeader() && leaderTroop.getUserId() == user.getId(), "user %d cann't withdraw troop %d", user.getId(), leaderTroop.getId());

        TroopService.instance.recallMarch(user.getId(), troopId);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemRallyRecall;
    }

}
