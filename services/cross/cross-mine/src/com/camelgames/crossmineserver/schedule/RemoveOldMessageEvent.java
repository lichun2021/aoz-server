package com.camelgames.crossmineserver.schedule;

import java.util.List;

import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.service.CrossMineMessageService;
import com.camelgames.crossmineserver.service.CrossMineService;

/**
 * 
 * @author ocean
 *
 */
public class RemoveOldMessageEvent extends CrossMineScheduleEvent {

    public RemoveOldMessageEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            List<Integer> serverIds = CrossMineService.instance.findAllServerIdsWithMerge();
            CrossMineMessageService.instance.removeOldMessage(serverIds);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
