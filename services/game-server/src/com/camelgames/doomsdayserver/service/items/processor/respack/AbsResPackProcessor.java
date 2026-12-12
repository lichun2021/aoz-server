package com.camelgames.doomsdayserver.service.items.processor.respack;

import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public abstract class AbsResPackProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        String effs = conf.getEffectValue2().replace(";", ",");
        Map<Integer, Integer> rewards = GameUtility.convertListStringToMap(effs);
        for (Entry<Integer, Integer> ent : rewards.entrySet()) {
            rewards.put(ent.getKey(), count * ent.getValue());
        }
        RewardService.getInstance().giveReward(user, rewards);
        OperateLogService.instance.logUserResPack(userId, this.type(), rewards);
        return null;
    }

}
