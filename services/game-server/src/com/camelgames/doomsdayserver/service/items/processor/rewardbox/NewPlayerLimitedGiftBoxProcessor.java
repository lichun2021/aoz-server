package com.camelgames.doomsdayserver.service.items.processor.rewardbox;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

/**
 * @Title: NewPlayerLimitedGiftBoxProcessor
 * @ClassName: com.camelgames.doomsdayserver.service.items.processor.rewardbox.NewPlayerLimitedGiftBoxProcessor.java
 * @Description: 新玩家限定礼盒使用操作类
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-11-13
 */
public class NewPlayerLimitedGiftBoxProcessor extends AbsRewardBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.newPlayerLimitedGiftBox;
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