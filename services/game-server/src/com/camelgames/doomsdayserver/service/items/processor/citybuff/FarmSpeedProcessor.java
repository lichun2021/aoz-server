package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.TroopService;

public final class FarmSpeedProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Object ret = super.doUse(userId, gid, level, count, params);
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userId);
        for (TroopInfo troop : troops) {
            if (troop.getMarchType() == MarchType.farm && troop.getStatus() == TroopStatus.stay) {
                FarmService.instance.startFarm(troop);
            }
        }
        return ret;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemFarmSpeed;
    }

}
