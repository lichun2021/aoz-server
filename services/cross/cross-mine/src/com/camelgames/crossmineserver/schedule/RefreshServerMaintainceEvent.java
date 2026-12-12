package com.camelgames.crossmineserver.schedule;

import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.service.ServerMaintainceService;

/**
 * 尝试重发消息
 * 
 * @author ocean
 *
 */
public class RefreshServerMaintainceEvent extends CrossMineScheduleEvent {

    public RefreshServerMaintainceEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            ServerMaintainceService.instance.addNormalMaintainceEvent();
            ServerMaintainceService.instance.refreshServerStatus(false);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
