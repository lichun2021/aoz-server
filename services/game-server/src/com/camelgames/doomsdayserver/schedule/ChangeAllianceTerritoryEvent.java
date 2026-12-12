package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.world.TerritoryManager;

public class ChangeAllianceTerritoryEvent extends ScheduleEvent {

    private long id;

    public ChangeAllianceTerritoryEvent(long id) {
        super(0);
        this.id = id;
    }

    @Override
    public void exec() {
        int totalSize = TerritoryManager.instance.getTotalAllianceTerritoryCount();
        WorldStageService.instance.changeWorldMission(id, totalSize, false);
    }

    @Override
    public String getId() {
        return "change_alliance_territory_" + id;
    }

}