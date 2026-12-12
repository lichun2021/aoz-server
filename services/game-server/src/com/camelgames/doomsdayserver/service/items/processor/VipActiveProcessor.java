package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.tools.Time;

public final class VipActiveProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        long duration = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * Time.Second * count;

        CityBuffService.instance.increaseVipTime(user, duration);

        OpenServerActivityService.instance.recordActivateVIPAndMonthlyCardStar1(userId);

        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.ActiveVIP, 1);
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemVipActive;
    }

}
