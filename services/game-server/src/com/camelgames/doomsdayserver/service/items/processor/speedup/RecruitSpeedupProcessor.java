package com.camelgames.doomsdayserver.service.items.processor.speedup;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.rpc.RPCErrorType;

public final class RecruitSpeedupProcessor extends AbsSpeedUpBaseProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemRecruitSpeedup;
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
        Assertion.isTrue(
                build.getGid() == GlobalType.cityBarracks.id() || build.getGid() == GlobalType.cityMachineBarrack.id()
                        || build.getGid() == GlobalType.cityHightechBarrack.id() || build.getGid() == GlobalType.cityDrillField.id()
                        || build.getGid() == GlobalType.zombiePetBuilding.id(),
                RPCErrorType.ErrorDataError, "recruit speed up not allowed in use building %d", build.getGid());
        Assertion.isTrue(build.isProducing(), RPCErrorType.ErrorDataError, "recruit speed up not allowed in use status %s", BuildingStatus.producing);
    }
}
