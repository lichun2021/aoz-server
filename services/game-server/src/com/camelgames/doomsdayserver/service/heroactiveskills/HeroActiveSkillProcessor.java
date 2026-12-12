package com.camelgames.doomsdayserver.service.heroactiveskills;

import com.camelgames.doomsdayserver.GameEnums.HeroSkillType;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.AccountService;

public abstract class HeroActiveSkillProcessor {

    protected abstract Object doUse(UserInfo user, HeroActiveSkill skill, UserInfo targetUser);

    public Object use(long userId, HeroActiveSkill skill,long targetUserId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserInfo targetUser = AccountService.instance.getUserInfo(targetUserId);
        return doUse(user, skill,targetUser);
    }

    public abstract HeroSkillType type();
}
