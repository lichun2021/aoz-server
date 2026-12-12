package com.camelgames.doomsdayserver.service.items.processor.box;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

import java.util.List;

public class ItemTitanSkinChipBoxProcessor extends AbsBoxProcessor {
    @Override
    public GlobalType type() {
        return GlobalType.itemTitanSkinChipBox;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        ItemConf.ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        int requiredCityLevel = ConfUtil.getDataLevel(lvlConf.getEffectValue1());
        int cityLevel = worldUser.getCityLevel();
        Assertion.isTrue(cityLevel >= requiredCityLevel, "user %d city level %d not enough, need level %d.", userId, cityLevel, requiredCityLevel);
        int exchangeGid = Integer.parseInt(params[0].toString());
        Reward reward = RewardUtil.from(lvlConf.getEffectValue2()).stream()
                .filter(r -> r.getId() == exchangeGid)
                .map(r -> new Reward(r.getId(), r.getLevel() - 1, r.getCount() * count))
                .findFirst().orElse(null);
        Assertion.notNull(reward, RPCErrorType.ErrorDataError, "user %d ItemTitanSkinChipBoxProcessor reward is null. gid %d", userId, exchangeGid);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RewardService.getInstance().giveReward(user, reward);
        return reward;
    }
}
