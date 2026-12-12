package com.camelgames.doomsdayserver.service.heroactiveskills.precessor;

import com.camelgames.doomsdayserver.GameEnums.HeroSkillType;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.schedule.FinishHeroActiveSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.heroactiveskills.HeroActiveSkillProcessor;

public class HeroSkillBattleShieldProcessor extends HeroActiveSkillProcessor {

    @Override
    protected Object doUse(UserInfo user, HeroActiveSkill skill, UserInfo targetUser) {
        skill.inBuff();
        HeroService.instance.update(skill,skill.getHeroGid());

        ScheduleEventManager.instance.submit(new FinishHeroActiveSkillEvent(user.getId(), skill.getState(), skill.getId(), skill.getFinishTime(), skill.getHeroGid()));
        HeroService.instance.recordSkillUseLog(user.getId(), skill.getId(), skill.getGid(), skill.getStartTime(), skill.getFinishTime());
        CityService.instance.syncEnterWildMap(user.getId());
        return null;
    }

    @Override
    public HeroSkillType type() {
        return HeroSkillType.battleShield;
    }

}
