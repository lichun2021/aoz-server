package com.camelgames.crossmineserver.schedule;

import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;

/**
 * 根据玩家的等级数量检查矿的数量
 * 
 * @author ocean
 *
 */
public class CheckMineCountEvent extends CrossMineScheduleEvent {

    @Override
    public void exec() {
        CrossMineLoggerService.debug("CheckMineCountEvent start...");
        CrossMineService.instance.refreshMineCount();

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
