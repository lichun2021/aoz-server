package com.camelgames.doomsdayserver.service.items.processor.rewardbox;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.google.common.collect.Lists;

public abstract class AbsRewardBoxProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        List<Reward> rewards = Lists.newArrayList();
        ConfUtil.parseReward(lvlConf.getEffectValue2(), rewards);
        RewardService.getInstance().giveRewards(user, rewards);

        ItemService.instance.checkCityLvGift(userId, rewards);

        return rewards;
    }



}
