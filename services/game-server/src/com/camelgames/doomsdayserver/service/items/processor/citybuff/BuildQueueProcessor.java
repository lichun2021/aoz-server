package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.List;

import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.google.common.collect.Lists;

public final class BuildQueueProcessor extends AbsCityBuffAccmulateProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemBuildQueue;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        List<CityBuff> buffList = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff buff : buffList) {
            if (buff.getGid() == GlobalType.itemBuildQueue.id() && buff.isPermanentSkin()) {
                ItemConf conf = ItemConfManager.getInstance().getItemConf(buff.getGid());
                int mojo = conf.getLevelConf(level).getMojo() * count;
                List<Reward> rewards = Lists.newArrayList();
                rewards.add(new Reward(GlobalType.freeMojo, mojo));
                RewardService.getInstance().giveRewards(AccountService.instance.getUserInfo(userId), rewards);
                return rewards;
            }
        }
        return super.doUse(userId, gid, level, count, params);
    }
}
