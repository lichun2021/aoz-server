package com.camelgames.doomsdayserver.service.items;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.TutorialService;

public abstract class UsableItemProcessor {

    protected abstract Object doUse(long userId, int gid, int level, int count, Object... params);

    public Object use(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(gid == type().getId(), "error, Item :[%d] type:[%d]", gid, type().getId());
//        UserTaskService.instance.recordUseItem(userId, gid);
        TutorialService.instance.recordTutorTask(userId, TutorialType.UseItem, gid, count);
        return doUse(userId, gid, level, count, params);
    }

    public abstract GlobalType type();
}
