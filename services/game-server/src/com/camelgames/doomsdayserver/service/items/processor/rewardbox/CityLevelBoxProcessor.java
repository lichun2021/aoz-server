package com.camelgames.doomsdayserver.service.items.processor.rewardbox;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class CityLevelBoxProcessor extends AbsRewardBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemCityLevel;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        int requiredCityLevel = ConfUtil.getDataLevel(lvlConf.getEffectValue1());
        int cityLevel = worldUser.getCityLevel();
        Assertion.isTrue(cityLevel >= requiredCityLevel, "city level not enough! user=%d, citylevel=%d, item level=%d", userId, cityLevel,
                requiredCityLevel);

        return super.doUse(userId, gid, level, count, params);
    }
}