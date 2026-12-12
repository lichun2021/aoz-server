package com.camelgames.survialwarserver.schedule;

import com.alibaba.fastjson.JSON;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.world.WorldServerManager;

public class PrintOnlineServerIdEvent extends SurvivalScheduleEvent {

    public PrintOnlineServerIdEvent() {
        super(0);
    }

    @Override
    public void exec() {
    	String onlineServers = JSON.toJSONString(WorldServerManager.getInstance().onlineServers());
        LoggerService.debug("online_server:" + onlineServers);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
