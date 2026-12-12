package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.BuildingConf;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;

public final class MoveInnerBuildingProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        int oldPos = Integer.valueOf(params[0].toString());
        int newPos = Integer.valueOf(params[1].toString());
        Building oldBuilding = CityService.instance.getBuildingByPos(user, oldPos);
        Assertion.notNull(oldBuilding, RPCErrorType.ErrorDataError, "user %d old pos %d has no building", user.getId(), oldPos);

        BuildingConf oldBuildingConf = BuildingConfManager.getInstance().getBuildingConfByGid(oldBuilding.getGid());
        if (oldBuildingConf == null || !oldBuildingConf.isCanMove()) {
            throw new UnknownException();
        }
        oldBuildingConf.checkPos(newPos);
        Building newBuilding = CityService.instance.getBuildingByPos(user, newPos);
        if (newBuilding != null) {
            BuildingConf newBuildingConf = BuildingConfManager.getInstance().getBuildingConfByGid(newBuilding.getGid());
            if (newBuildingConf == null || !newBuildingConf.isCanMove()) {
                throw new UnknownException();
            }
            newBuilding.setBuildPosition(oldPos);
            CityService.instance.update(newBuilding);
        }

        oldBuilding.setBuildPosition(newPos);
        CityService.instance.update(oldBuilding);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemMoveInnerBuilding;
    }

}
