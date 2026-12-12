package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public final class ChangeUserNameProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        Assertion.isTrue(count == 1, "item use error");

        String userName = params[0].toString();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.USER_NAME);
        AccountService.instance.setName(user, userName, true);

        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.ChangeName, 1);
        
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemChangeUserName;
    }

}
