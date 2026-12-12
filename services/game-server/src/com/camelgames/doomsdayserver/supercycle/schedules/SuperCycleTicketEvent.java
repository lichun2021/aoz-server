package com.camelgames.doomsdayserver.supercycle.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.SpaceWarFlagTicket;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarFlagTicket;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.supercycle.SuperCycleTicketService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class SuperCycleTicketEvent extends ScheduleEvent {

    private static final int LIMIT_COUNT = 400;

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        JdbcDBTool dbTool = SuperCycleTicketService.instance.getStorageManager().getDbTool();

        List<SpaceWarFlagTicket> swtickets = dbTool.queryList("select * from " + SpaceWarFlagTicket.EntryTableName + " where ticket_time=0 limit " + LIMIT_COUNT, SpaceWarFlagTicket.class, new Object[] {});
        for (SpaceWarFlagTicket ticket : swtickets) {
            SuperCycleTicketService.instance.giveSpaceWarTicket(ticket);
        }

        List<SuperCarnivalWarFlagTicket> cwtickets = dbTool.queryList("select * from " + SuperCarnivalWarFlagTicket.EntryTableName + " where ticket_time=0 limit " + LIMIT_COUNT,
                SuperCarnivalWarFlagTicket.class, new Object[] {});
        for (SuperCarnivalWarFlagTicket ticket : cwtickets) {
            SuperCycleTicketService.instance.giveSuperCarnivalWarTicket(ticket);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}