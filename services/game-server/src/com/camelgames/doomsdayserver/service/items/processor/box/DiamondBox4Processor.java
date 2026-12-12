package com.camelgames.doomsdayserver.service.items.processor.box;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

public class DiamondBox4Processor extends AbsBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.diamondBox4;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        ItemConf.ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        int requiredCityLevel = ConfUtil.getDataLevel(lvlConf.getEffectValue1());
        int cityLevel = worldUser.getCityLevel();
        Assertion.isTrue(cityLevel >= requiredCityLevel, RPCErrorType.ErrorCityLevelLimit,"city level not enough! user=%d,gid=%d, citylevel=%d, item level=%d",
                userId, gid, cityLevel, requiredCityLevel);
        return super.doUse(userId, gid, level, count, params);
    }

}
