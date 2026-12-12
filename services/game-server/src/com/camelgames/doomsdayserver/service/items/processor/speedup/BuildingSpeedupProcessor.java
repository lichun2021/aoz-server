package com.camelgames.doomsdayserver.service.items.processor.speedup;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.rpc.RPCErrorType;

public final class BuildingSpeedupProcessor extends AbsSpeedUpBaseProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemBuildingSpeedup;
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
        Assertion.isTrue(build.isContruct() || build.isUpgrade() || build.isDemolishing(), RPCErrorType.ErrorDataError, "buidling status %s not allowed to speed up", build.getStatus());
    }
}
