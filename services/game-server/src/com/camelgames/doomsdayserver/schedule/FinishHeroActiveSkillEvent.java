package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.HeroSkillStatus;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class FinishHeroActiveSkillEvent extends ScheduleEvent {

    private long userId;
    private long skillId;
    private HeroSkillStatus status;
    private int heroGid;

    public FinishHeroActiveSkillEvent(long userId, HeroSkillStatus status, long skillId, int finishTime, int heroGid) {
        super(finishTime * Time.Second - Time.nowLong());
        this.userId = userId;
        this.skillId = skillId;
        this.status = status;
        this.heroGid = heroGid;
    }

    @Override
    public void exec() {
        boolean canExec = false;
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        if(!userInfo.isJumpedCrossWar()){
            canExec = true;
        }
        if(userInfo.isJumpedCrossWar() && userInfo.getJumpedServerId() == ConstantConfig.server_id){
            canExec = true;
        }
        if (canExec) {
            if (status == HeroSkillStatus.inBuff) {
                HeroActiveSkill skill = HeroService.instance.getHeroActiveSkill(userId, skillId);
                skill.inCD();
                HeroService.instance.update(skill,heroGid);
                
                LoggerService.debug("FinishHeroActiveSkillEvent skillId {} inBuffToinCd status {}", skillId,skill.getState().id());

                ScheduleEventManager.instance.submit(new FinishHeroActiveSkillEvent(userId, HeroSkillStatus.inCD, skill.getId(), skill.getFinishTime(),heroGid));
            } else if (status == HeroSkillStatus.inCD) {
                HeroActiveSkill skill = HeroService.instance.getHeroActiveSkill(userId, skillId);
                skill.learn();
                LoggerService.debug("FinishHeroActiveSkillEvent skillId {} inCDToLearn status {}", skillId,skill.getState().id());
                HeroService.instance.update(skill,heroGid);
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
    }

    @Override
    public String getId() {
        return getEventName(userId, skillId);
    }

    public static String getEventName(long userId, long skillId) {
        return FinishHeroActiveSkillEvent.class.getSimpleName() + "_" + userId + "_" + skillId;
    }

}
