package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarLiveManager;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.tools.Time;

public class LoadAllianceWarLiveEvent extends ScheduleEvent {

    public LoadAllianceWarLiveEvent() {
        super(Time.Minute * 5);
    }

    @Override
    public void exec() {
        try {
            AllianceWarLiveManager.instance.load();
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        } finally {
            ScheduleEventManager.instance.submit(new LoadAllianceWarLiveEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
