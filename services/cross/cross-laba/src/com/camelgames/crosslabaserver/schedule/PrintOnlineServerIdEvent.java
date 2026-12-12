package com.camelgames.crosslabaserver.schedule;

import com.alibaba.fastjson.JSON;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.camelgames.crosslabaserver.world.WorldLabaServerManager;

public class PrintOnlineServerIdEvent extends CrossLabaScheduleEvent {

    public PrintOnlineServerIdEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug("online_server:" + JSON.toJSONString(WorldLabaServerManager.getInstance().onlineServers()));
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
