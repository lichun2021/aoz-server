package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.ViewService;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;

public class AllianceWarBeginFightEvent extends ScheduleEvent {
    private long warId;

    public AllianceWarBeginFightEvent(long delay, long warId) {
        super(delay);
        this.warId = warId;
    }

    @Override
    public void exec() {
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarWrite(warId);
        ViewAlliBattleUpdataUserData userData = ViewService.instance.createWarBeginFightMessage(war);
        RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
        response.isBroadcast = true;
        response.userData = userData;
        response.users = war.getAllWatchers();
        response.success = true;

        WorldMessage message = new WorldMessage(response, warId);
        message.setWatchers(response.users);
        WorldMessageManager.instance.send(message);

        AllianceWarReplayService.instance.tryToInitReplay(AllianceWarService.instance.getDeclare(warId));

    }
}
