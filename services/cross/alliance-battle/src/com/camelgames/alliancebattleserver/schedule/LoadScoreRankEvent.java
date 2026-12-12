package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.rank.CrossRankManager;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.tools.Time;

public class LoadScoreRankEvent extends ScheduleEvent {

    public LoadScoreRankEvent(long delay) {
        super(delay);
    }

    @Override
    public void exec() {
        try {
            CrossRankManager.instance.load();
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        } finally {
            ScheduleEventManager.instance.submit(new LoadScoreRankEvent(Time.Minute));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
