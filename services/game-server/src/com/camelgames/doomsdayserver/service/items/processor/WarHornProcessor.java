package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public class WarHornProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        int i = GameUtility.convertStringToList(conf.getEffectValue2(), Integer.class).get(1) * count;
        RewardService.getInstance().giveReward(user, gid, i, ItemInfo.DefaultLevel);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemWarHorn;
    }

}
