package com.camelgames.doomsdayserver.service.items.processor.speedup;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.rpc.RPCErrorType;

public final class CureSpeedUpProcessor extends AbsSpeedUpBaseProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemCureSpeedUp;
    }

    @Override 
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        super.doUse(userId, gid, level, count, params);
        return null;
    }
    
    @Override
    protected void check(UserInfo user, long id) {
        Building build = CityService.instance.getBuildingById(user, id);
        Assertion.notNull(build, RPCErrorType.ErrorDataError, "userid=[%d] buildId=[%d] not exist", user.getId(), id);
        Assertion.isTrue(build.getGid() == GlobalType.cityHospital.id(), RPCErrorType.ErrorDataError, "cur speed up item not allowed to use in building %d", build.getGid());
        Assertion.isTrue(build.isProducing(), RPCErrorType.ErrorDataError, "cur speed up item not allowed in use %s", BuildingStatus.producing);
    }

}
