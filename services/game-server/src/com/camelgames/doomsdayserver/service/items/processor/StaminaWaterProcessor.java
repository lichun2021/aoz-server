package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public class StaminaWaterProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        int grow = conf.getEffectValue1() * count;

        RewardService.getInstance().giveReward(user, GlobalType.stamina.id(), grow, 0, false);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemStaminaWater;
    }

}
