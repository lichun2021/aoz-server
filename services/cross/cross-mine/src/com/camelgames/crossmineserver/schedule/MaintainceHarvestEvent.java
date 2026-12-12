package com.camelgames.crossmineserver.schedule;

import com.camelgames.crossmineserver.service.ServerMaintainceService;

/**
 * 维护自动收矿
 * 
 * @author ocean
 *
 */
public class MaintainceHarvestEvent extends CrossMineScheduleEvent {
    private int serverId;

    public MaintainceHarvestEvent(int serverId, long delay) {
        super(delay);
        this.serverId = serverId;
    }
    @Override
    public void exec() {
        ServerMaintainceService.instance.harvestServerUsers(serverId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + serverId;
    }

}
