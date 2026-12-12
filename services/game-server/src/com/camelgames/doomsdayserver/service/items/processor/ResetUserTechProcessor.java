package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.UserTechService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public class ResetUserTechProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserTechService.instance.reset(user);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemResetUserTech;
    }

}
