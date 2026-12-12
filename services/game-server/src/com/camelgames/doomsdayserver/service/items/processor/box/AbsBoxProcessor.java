package com.camelgames.doomsdayserver.service.items.processor.box;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public abstract class AbsBoxProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        RandomElementFactory<Reward> randoms = new RandomElementFactory<Reward>();

        List<Integer> list = GameUtility.convertStringToList(lvlConf.getEffectValue2().replace(";", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 4) {
            Reward reward = new Reward(list.get(index), ConfUtil.getDataLevel(list.get(index + 1)), list.get(index + 2));
            int probs = list.get(index + 3);
            randoms.add(reward, probs);
        }

        List<Reward> rewards = Lists.newArrayList();
        for (int i = 0; i < count; i++) {
            RewardUtil.combine(rewards, randoms.get());
        }

        RewardService.getInstance().giveRewards(user, rewards);

        return rewards;
    }

}
