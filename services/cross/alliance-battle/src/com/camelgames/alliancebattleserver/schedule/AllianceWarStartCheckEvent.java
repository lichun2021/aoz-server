package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.tools.Time;

public class AllianceWarStartCheckEvent extends ScheduleEvent {

    public AllianceWarStartCheckEvent(long delay) {
        super(delay);
    }

    @Override
    public void exec() {
        try {
            LoggerService.debug("AllianceWarStartCheckEvent begin serverId:{}", AllianceWarConstantConfig.alli_battle_server_id);
            AllianceWarService.instance.tryToLoadStartWarEvent();
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error" + e.getMessage());
        } finally {
            ScheduleEventManager.instance.submit(new AllianceWarStartCheckEvent(Time.Minute));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
