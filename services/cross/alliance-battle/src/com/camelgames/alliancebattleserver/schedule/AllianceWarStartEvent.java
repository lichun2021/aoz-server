package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarDeclareService;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.tools.Time;

public class AllianceWarStartEvent extends ScheduleEvent {

    private long declareId;

    public AllianceWarStartEvent(long declareId, long delay) {
        super(delay);
        this.declareId = declareId;

    }

    @Override
    public void exec() {
        AlliBattle declare = AllianceWarService.instance.getDeclare(declareId);
        if (declare == null || declare.getStatus() != CrossWarStatus.waiting) {
            LoggerService.debug("allibattle start error id:{},warStatus:{}", declareId, declare == null ? null : declare.getStatus());
            return;
        }
        if (Time.nowLong() > declare.getFinishTime()) {
            // 已经过期,简单将declare设置过期即可
            LoggerService.debug("allibattle start error finish time is come finishTime:{},id:{}", declare.getFinishTime(), declare.getId());
            declare.setStatus(CrossWarStatus.exception);
            AllianceWarDeclareService.instance.updateCrossWarDeclare(declare);
        } else {
            AllianceWarService.instance.startWar(declareId);
        }
    }

    @Override
    public void onFailed(Throwable e) {
        // 开始战斗失败,这场战斗能不能开启 只能等下次全局定时器启动
        LoggerService.error("AllianceWarStartEvent-error declareId:{}", declareId);
    }

    @Override
    public String getId() {
        return getEventId(declareId);
    }

    public static String getEventId(long warId) {
        return AllianceWarStartEvent.class.getName() + warId;
    }

}
