package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceSkill;
import com.camelgames.doomsdayserver.service.alliance.AllianceSkillService;
import com.camelgames.tools.Time;

public class FinishedAllianceSkillEvent extends ScheduleEvent {

    private long allianceId;
    private long skillId;
   
    public FinishedAllianceSkillEvent(AllianceSkill allianceSkill) {
        super(allianceSkill.getFinishTime() * Time.Second - Time.nowLong());
        allianceId = allianceSkill.getAllianceId();
        skillId = allianceSkill.getId();
    }

    @Override
    public void exec() {
        AllianceSkill skill = AllianceSkillService.instance.getAllianceSkill(allianceId, skillId);
       if(skill!= null){
           AllianceSkillService.instance.checkAllianceAllSkillStatus(skill);
           }
     }

    @Override
    public String getId() {
        return getEventName(allianceId, skillId);
    }

    public static String getEventName(long userId, long skillId) {
        return FinishedAllianceSkillEvent.class.getSimpleName() + "_" + userId + "_" + skillId;
    }
}