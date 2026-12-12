package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;

public class AllianceBossWarFinishEvent extends ScheduleEvent {
    long allianceId;
    long globalStateId;
    boolean isMainCityDestroy;

    public AllianceBossWarFinishEvent(long delay, long allianceId, long globalStateId) {
        super(delay);
        this.allianceId = allianceId;
        this.globalStateId = globalStateId;
        LoggerService.debug("start AllianceBossWarFinishEvent alliance:{},stateId:{},delay:{}", allianceId, globalStateId, delay);
    }

    public AllianceBossWarFinishEvent(long delay, long allianceId, long globalStateId, boolean mainCityDestroy) {
        super(delay);
        this.allianceId = allianceId;
        this.globalStateId = globalStateId;
        this.isMainCityDestroy = mainCityDestroy;
    }

    @Override
    public String getId() {
        return String.format("%s%d", this.getClass().getName(), allianceId);
    }

    @Override
    public void exec() {
        AllianceBossState state = null;
        LoggerService.debug("trigger AllianceBossWarFinishEvent alliance:{},stateId:{},isMainCityDestroy:{}", allianceId, globalStateId, isMainCityDestroy);
        if (isMainCityDestroy) {
            state = AllianceBossService.instance.closeAllianceBossBecauseofMainCityDestory(allianceId);
        } else {
            state = AllianceBossService.instance.closeAllianceBossByAllianceId(allianceId, globalStateId);
        }

        if (state == null) {
            // test删除 或者误删除,需要检查数据是否异常

        } else if (!state.isClosed()) {
            // 延迟30秒执行
            ScheduleEventManager.instance.submit(new AllianceBossWarFinishEvent(30 * 1000L, allianceId, globalStateId, isMainCityDestroy));
        }

    }

    @Override
    public void onFailed(Throwable e) {
        // 可能出现的异常 有 lock异常,nullpointer异常
        ScheduleEventManager.instance.submit(new AllianceBossWarFinishEvent(30 * 1000L, allianceId, globalStateId, isMainCityDestroy));

    }

}
