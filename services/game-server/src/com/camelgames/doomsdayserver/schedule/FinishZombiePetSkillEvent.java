package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.ZombiePetSkill;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.tools.Time;

public class FinishZombiePetSkillEvent extends ScheduleEvent {
    long userId;
    int petGid;
    int skillGid;

    @Override
    public void exec() {
        ZombiePetSkill skill = ZombiePetService.instance.getZombiePetSkill(userId, petGid, skillGid);
        if (skill == null) {
            LoggerService.error("FinishZombiePetSkillEvent can not find skill!user={}, petGid={}, skillGid={}", userId, petGid, skillGid);
            return;
        }
        if (skill.inCD()) {
            long now = Time.nowLong();
            if (skill.getFinishTime() < now) {
                skill.markStateAvailable();
                ZombiePetService.instance.update(skill, true);
            } else {
                ScheduleEventManager.instance.submit(new FinishZombiePetSkillEvent(skill.getUserId(), petGid, skillGid, skill.getFinishTime()));
            }
        }
    }

    public FinishZombiePetSkillEvent(long userId, int petGid, int skillGid, long finishTime) {
        super(finishTime - Time.nowLong() + 100);
        this.petGid = petGid;
        this.userId = userId;
        this.skillGid = skillGid;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId + "_" + petGid + "_" + skillGid;
    }
}
