package com.camelgames.doomsdayserver.service.heroactiveskills.precessor;

import com.camelgames.doomsdayserver.GameEnums.HeroSkillType;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.heroactiveskills.HeroActiveSkillProcessor;

public class HeroSkillKillSoliderProcessor extends HeroActiveSkillProcessor {

    @Override
    protected Object doUse(UserInfo user, HeroActiveSkill skill, UserInfo targetUser) {
        skill.inBuff();
        HeroService.instance.update(skill,skill.getHeroGid());

        HeroService.instance.recordSkillUseLog(user.getId(), skill.getId(), skill.getGid(), skill.getStartTime(), skill.getFinishTime());
        return null;
    }

    @Override
    public HeroSkillType type() {
        return HeroSkillType.killSolider;
    }

}
