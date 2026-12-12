package com.camelgames.doomsdayserver.service.items.processor.respack;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.google.common.collect.Lists;

public final class ResBoxProcessor extends AbsResPackProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        List<Reward> ret = Lists.newArrayList();
        String effs = conf.getEffectValue2().replace(";", ",");
        Map<Integer, Integer> rewards = GameUtility.convertListStringToMap(effs);
        for (Entry<Integer, Integer> ent : rewards.entrySet()) {
            ret.add(new Reward(ent.getKey(), 0, count * ent.getValue()));
        }
        RewardService.getInstance().giveRewards(user, ret);

        return ret;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemResBox;
    }

}
