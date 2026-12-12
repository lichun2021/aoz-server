package com.camelgames.valleywarserver.schedule;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.world.WorldServerManager;

public class PrintOnlineServerIdEvent extends ScheduleEvent {

    public PrintOnlineServerIdEvent() {
        super(Time.Minute / 2);
    }

    @Override
    public void exec() {
        try {
            LoggerService.debug("online_server:" + JSON.toJSONString(WorldServerManager.instance.onlineServers()));
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error", e);
        } finally {
            ScheduleEventManager.instance.submit(new PrintOnlineServerIdEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
