package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.tools.Time;

public class StartCheckAllianceBattleJoinUserEvent extends ScheduleEvent {

    public StartCheckAllianceBattleJoinUserEvent() {
        super(10 * Time.Minute);
    }

    @Override
    public void exec() {
        try {
            LoggerService.debug("start check_event :" + this.getId());
            ScheduleEventManager.instance.submit(new CheckAllianceBattleJoinUserEvent());
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error!", e);
        } finally {
            ScheduleEventManager.instance.submit(new StartCheckAllianceBattleJoinUserEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
