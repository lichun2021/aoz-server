package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class AlliPveWarStartEvent extends ScheduleEvent {
    private long declareId;

    public AlliPveWarStartEvent(long declareId, long delay) {
        super(delay);
        this.declareId = declareId;

    }

    @Override
    public void exec() {
        AllianceRaid declare = AllianceRaidService.instance.getRaidById(declareId);
        if (declare == null || declare.getStatus() != AllianceRaidStatus.waiting) {
            LoggerService.debug("allibattle start error id:{},warStatus:{}", declareId, declare == null ? null : declare.getStatus());
            return;
        }
        if (Time.nowLong() > declare.getFinishTime()) {
            // 已经过期,简单将declare设置过期即可
            LoggerService.debug("allibattle start error finish time is come finishTime:{},id:{}", declare.getFinishTime(), declare.getId());
            declare.setStatus(AllianceRaidStatus.exception);
            AllianceRaidService.instance.update(declare);
        } else {
            AlliancePveWarService.instance.startWar(declareId);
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
        return AlliPveWarStartEvent.class.getName() + warId;
    }
}
