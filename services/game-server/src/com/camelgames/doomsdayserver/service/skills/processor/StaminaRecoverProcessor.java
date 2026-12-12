package com.camelgames.doomsdayserver.service.skills.processor;

import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.schedule.FinishSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.skills.SkillProcessor;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.google.common.collect.Lists;

public class StaminaRecoverProcessor extends SkillProcessor {

    @Override
    protected Object doUse(UserInfo user, UserSkill skill) {
        int addStamina = ConfigManager.getInstance().getUserSkillConfMap().get(skill.getGid()).getEffect(TechEffectType.staminaAdd.id());
        RewardService.getInstance().giveReward(user, GlobalType.stamina.id(), addStamina, 0, false);

        skill.inCD();
        SkillService.instance.update(skill);

        ScheduleEventManager.instance.submit(new FinishSkillEvent(user.getId(), skill.getState(), skill.getGid(), skill.getFinishTime()));

        Reward reward = new Reward(GlobalType.stamina.id(), ItemInfo.DefaultLevel, addStamina);
        return Lists.newArrayList(reward);
    }

    @Override
    public SkillType type() {
        return SkillType.StaminaRecover;
    }

}
