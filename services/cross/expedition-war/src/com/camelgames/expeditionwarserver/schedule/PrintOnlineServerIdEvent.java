package com.camelgames.expeditionwarserver.schedule;

import com.alibaba.fastjson.JSON;
import com.camelgames.expeditionwarserver.world.WorldServerManager;
import com.camelgames.doomsdayserver.service.LoggerService;

public class PrintOnlineServerIdEvent extends ExpeditionScheduleEvent {

    public PrintOnlineServerIdEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug("online_server:" + JSON.toJSONString(WorldServerManager.getInstance().onlineServers()));
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
