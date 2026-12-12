package com.camelgames.doomsdayserver.service.items.processor.citybuff.resadd;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsCityBuffAccmulateProcessor;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public final class MagicCrystalProductionAddProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        boolean isBuild = false;
        List<BuildingStatus> status = Lists.newArrayList(BuildingStatus.idle, BuildingStatus.construct, BuildingStatus.producing, BuildingStatus.harvest, BuildingStatus.upgrading);
        List<Building> builds = CityService.instance.getBuildings(userId);
        for (Building building : builds) {
            if (building.getGid() == GlobalType.cityMagicCrystalOre.id() && status.contains(building.getStatus())) {
                isBuild = true;
                break;
            }
        }
        Assertion.isTrue(isBuild, RPCErrorType.ErrorDataError, "user %d not build the magic crystal ore", userId);
        return super.doUse(userId, gid, level, count, params);
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemMagicCrystalProductionAdd;
    }

}
