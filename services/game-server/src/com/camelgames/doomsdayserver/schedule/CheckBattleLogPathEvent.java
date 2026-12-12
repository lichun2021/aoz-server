package com.camelgames.doomsdayserver.schedule;

import java.io.File;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CheckBattleLogPathEvent extends ScheduleEvent {

    public CheckBattleLogPathEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            long t = System.currentTimeMillis();
            new File(GameUtility.getBattleLogPath(t)).mkdirs();
            new File(GameUtility.getBattleLogPath(t + 24L * 3600 * 1000)).mkdirs();
        } catch (Throwable e) {
            LoggerService.error("check battle log path error error", e);
        }
    }
}
