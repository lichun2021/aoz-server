package com.camelgames.doomsdayserver.service.skills;

import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;

public abstract class SkillProcessor {

    protected abstract Object doUse(UserInfo user, UserSkill skill);

    public Object use(long userId) {
        int gid = this.type().id();

        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserSkill skill = SkillService.instance.findSkillByGid(userId, gid);

        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.UseSkill, 1);
        return doUse(user, skill);
    }

    public abstract SkillType type();
}
