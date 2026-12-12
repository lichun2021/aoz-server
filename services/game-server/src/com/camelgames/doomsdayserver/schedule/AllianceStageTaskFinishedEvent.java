package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.google.common.collect.Lists;

public class AllianceStageTaskFinishedEvent extends ScheduleEvent {

    private long allianceId;
    private AllianceTaskType type;
    private int taskid;

    public AllianceStageTaskFinishedEvent(long allianceId, AllianceTaskType type, int taskid, long delay) {
        super(delay);
        this.allianceId =  allianceId;
        this.type = type;
        this.taskid = taskid;
    }

    public AllianceStageTaskFinishedEvent(long allianceId, AllianceTaskType type, int taskid) {
        this(allianceId, type, taskid, 0);
    }

    @Override
    public void exec() {
//       Mails.sendAllianceStageTaskFinishMail(allianceId, type, taskid);
    	LoggerService.debug("AllianceStageTaskFinishedEvent allianceId {}, taskId {}",allianceId,taskid);
    	 WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
         if (alliance == null) {
             LoggerService.error("send allianceStageTask reward failed ! alliance %d not exists", allianceId);
             return;
         }

         List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
         for (AllianceMember mem : members) {
             UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(mem.getUserId());
             if (userInfoExt == null || userInfoExt.getAllianceStageTaskFinished().contains(taskid)){
                 continue;
             }
             
             userInfoExt.addAllianceStageCanReward(taskid);
             CommonResponse.getUpdate(mem.getUserId()).allianceStageTaskCanReward = Lists.newArrayList(userInfoExt.getAllianceStageTaskCanReward()) ;
             AccountExtService.instance.update(userInfoExt);
         }
    }

    @Override
    public String getId() {
        return "alli_stage_task_finished_" + allianceId + " " + taskid;
    }

}