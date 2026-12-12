package com.camelgames.doomsdayserver.service.items.processor.speedup;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.rpc.RPCErrorType;

public final class ResearchSpeedupProcessor extends AbsSpeedUpBaseProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemResearchSpeedup;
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
        Assertion.isTrue(build.getGid() == GlobalType.cityAcademy.id() || build.getGid() == GlobalType.cityWall.id() || build.getGid() == GlobalType.cityVehicleFactory.id(), RPCErrorType.ErrorDataError,
                "research speed up not allowed in use building %d", build.getGid());
        Assertion.isTrue(build.isProducing(), RPCErrorType.ErrorDataError, "research speed up not allowed in in use status %s", BuildingStatus.producing);
    }

}
