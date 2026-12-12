package com.camelgames.doomsdayserver.service.items.processor.speedup;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.rpc.RPCErrorType;

public final class SpeedUpProcessor extends AbsSpeedUpBaseProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemSpeedUp;
    }

    @Override
    protected void check(UserInfo user, long id) {
        Building build = CityService.instance.getBuildingById(user, id);
        Assertion.notNull(build, RPCErrorType.ErrorDataError, "userid=[%d] buildId=[%d] not exist", user.getId(), id);

        Assertion
                .isFalse(build.isIdle() || build.isHarvest(), RPCErrorType.ErrorDataError, "userid=[%d] buildId=[%d] itemId=[%d] status error [%s],", user.getId(), id, type().id(), build.getStatus());
    }

}
