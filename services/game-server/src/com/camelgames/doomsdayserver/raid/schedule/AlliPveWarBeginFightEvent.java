package com.camelgames.doomsdayserver.raid.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.raid.AlliancePveReplayService;
import com.camelgames.doomsdayserver.raid.BattleFieldViewService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class AlliPveWarBeginFightEvent extends ScheduleEvent {

    private long warId;

    public AlliPveWarBeginFightEvent(long delay, long raidId) {
        super(delay);
        this.warId = raidId;
    }

    @Override
    public void exec() {
        WorldAllianceRaid raid = WorldAllianceRaidManager.getInstance().getReadRaid(warId);
        RPCUpdateAlliBattleUserData.Response response = BattleFieldViewService.instance.createWarBeginFightMessage(raid);
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(warId);
        WorldMessageManager.instance.send(allPlayers, response);

        LoggerService.debug("allianceWarBiginFighEvent warId:{}", warId);

        AlliancePveReplayService.instance.tryToUpdate(raid.getId(), raid.getMapOffset(), raid.getMapIndex());
    }

}
