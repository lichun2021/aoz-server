package com.camelgames.nppaserver.schedule;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.nppaserver.world.WorldServerManager;

public class PrintOnlineServerIdEvent extends NppaScheduleEvent {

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
