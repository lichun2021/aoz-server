package com.camelgames.doomsdayserver.service.skills.processor;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.schedule.FinishSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.skills.SkillProcessor;
import com.camelgames.doomsdayserver.service.skills.SkillService;

public class FarmSpeedUpProcessor extends SkillProcessor {

    @Override
    protected Object doUse(UserInfo user, UserSkill skill) {
        skill.inBuff();
        SkillService.instance.update(skill);

        ScheduleEventManager.instance.submit(new FinishSkillEvent(user.getId(), skill.getState(), skill.getGid(), skill.getFinishTime()));

        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troop : troops) {
            if (troop.getMarchType() == MarchType.farm && troop.getStatus() == TroopStatus.stay) {
                FarmService.instance.startFarm(troop);
            }
        }
        return null;
    }

    @Override
    public SkillType type() {
        return SkillType.FarmSpeedUp;
    }

}
