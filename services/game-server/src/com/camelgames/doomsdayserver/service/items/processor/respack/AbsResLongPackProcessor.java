package com.camelgames.doomsdayserver.service.items.processor.respack;

import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ResSlot;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;

public abstract class AbsResLongPackProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        String effs = conf.getEffectValue2().replace(";", ",");
        Map<Integer, Integer> rewards = GameUtility.convertListStringToMap(effs);
        for (Entry<Integer, Integer> ent : rewards.entrySet()) {
            long product = (long) count * ent.getValue();
            Assertion.isTrue(product <= ConstantConfig.resourceLimit, RPCErrorType.ErrorItemUpperlimit, "user %d gid %d count %d use item count is exceed the upper limit", userId, gid, count);
            long resourcesCount = getResourcesCount(user, ent.getKey());
            Assertion.isTrue(resourcesCount + product <= ResSlot.getResLimit(), RPCErrorType.ErrorItemUpperlimit, "user %d gid %d count %d use item count is exceed the upper limit", userId, gid,
                    count);
            rewards.put(ent.getKey(), (int) product);
        }
        RewardService.getInstance().giveReward(user, rewards);

        OperateLogService.instance.logUserResPack(userId, this.type(), rewards);

        return null;
    }

    public long getResourcesCount(UserInfo user, int gid) {
        return 0;
    }

}
