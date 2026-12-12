package com.camelgames.doomsdayserver.service.items.processor.citybuff.resadd;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsCityBuffAccmulateProcessor;

public final class FoodProductionAddProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        super.doUse(userId, gid, level, count, params);
        
        UserTaskService.instance.recordResourceProductionByUpgradeBuild(userId, GlobalType.cityFoodMine);
        RandomTaskService.instance.recordUseProductionAddItem(userId, this.type());
        return null;
    }
    
    @Override
    public GlobalType type() {
        return GlobalType.itemFoodProductionAdd;
    }

}
