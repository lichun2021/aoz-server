package com.camelgames.doomsdayserver.service.items.processor.citymove;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.rpc.RPCErrorType;

public class MoveCityAllianceProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");
        List<Integer> list = GameUtility.convertStringToList(params[0].toString(), Integer.class);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isFalse(LegendWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join legend war", user.getId());
        Assertion.isFalse(SurvivalWarService.instance.isUserJoinWar(user.getId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", user.getId());
        long moveTo = MapNode.toId(list.get(0), list.get(1));
        WorldMapManager.instance.allianceMoveCity(userId, moveTo);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemMoveCityAlliance;
    }

}
