package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.SkillStatus;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class FinishSkillEvent extends ScheduleEvent {

    private long userId;
    private int gid;
    private SkillStatus status;

    public FinishSkillEvent(long userId, SkillStatus status, int gid, int finishTime) {
        super(finishTime * Time.Second - Time.nowLong());
        this.userId = userId;
        this.gid = gid;
        this.status = status;
    }

    @Override
    public void exec() {
        if (WorldUserManager.getInstance().exists(userId)) {
            if (status == SkillStatus.inBuff) {
                UserSkill skill = SkillService.instance.findSkillByGid(userId, gid);
                skill.inCD();
                SkillService.instance.update(skill);

                ScheduleEventManager.instance.submit(new FinishSkillEvent(userId, SkillStatus.inCD, gid, skill.getFinishTime()));
            } else if (status == SkillStatus.inCD) {
                UserSkill skill = SkillService.instance.findSkillByGid(userId, gid);
                skill.learn();
                SkillService.instance.update(skill);
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
    }

    @Override
    public String getId() {
        return getEventName(userId, gid);
    }

    public static String getEventName(long userId, int gid) {
        return FinishSkillEvent.class.getSimpleName() + "_" + userId + "_" + gid;
    }

}
