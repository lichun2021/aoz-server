package com.camelgames.doomsdayserver.service.skills.processor;

import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.schedule.FinishSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.skills.SkillProcessor;
import com.camelgames.doomsdayserver.service.skills.SkillService;

public class ExpansionTeamProcessor extends SkillProcessor {

    @Override
    protected Object doUse(UserInfo user, UserSkill skill) {
        skill.inBuff();
        SkillService.instance.update(skill);

        ScheduleEventManager.instance.submit(new FinishSkillEvent(user.getId(), skill.getState(), skill.getGid(), skill.getFinishTime()));

        return null;
    }

    @Override
    public SkillType type() {
        return SkillType.ExpansionTeam;
    }

}
