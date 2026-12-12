package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public final class StopBurningThenRecoverHpProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");

        UserInfo user = AccountService.instance.getUserInfo(userId);

        Assertion.isTrue(CityService.instance.getCityLevel(user.getId()) > GlobalConf.instance.getOutfireAllianceBuildingLevel(), RPCErrorType.ErrorOutfireAllianceBuilding1, "");

        AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
        Assertion.notNull(member, RPCErrorType.ErrorDataError, "");
        Assertion.isTrue(member.getJoinTime() + GlobalConf.instance.getOutfireAllianceBuildingCD() < Time.nowInt(), RPCErrorType.ErrorOutfireAllianceBuilding2, "");

        long buildingId = (Long) params[0];
        AllianceBuildingService.instance.outfireThenRecoverToMax(userId, buildingId);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemStopBurningThenRecoverHp;
    }

}
