package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public final class ChangeUserAvatarProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");
        long icon = Long.parseLong(params[0].toString());

        UserIconService.instance.setSystemIcon(userId, icon);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemChangeUserAvatar;
    }

}
