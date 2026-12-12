package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;

public class ServerRestartEvent extends ScheduleEvent {

    private long startTime;
    private long endTime;

    public ServerRestartEvent(long startTime, long endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Override
    public void exec() {
        RewardLog log = new RewardLog(0, 0, 0, String.valueOf(startTime), String.valueOf(endTime));
        log.setLogName("server_restart");
        RequestContext.addRewardLog(ConstantConfig.server_id, log);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName().toString();
    }

}
