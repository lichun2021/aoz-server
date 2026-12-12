package com.camelgames.robot.fsm2.model.fsm.event.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetAllianceRecordRank;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserSwQueryRecordRank extends UserCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCSWGetAllianceRecordRank.Request request = new RPCSWGetAllianceRecordRank.Request();
        if (user.getSwWarId() != null) {
            request.warId = user.getSwWarId();
        } else {
            request.warId = 8;
        }
        user.getTcp().sendMessage(this, request);
    }
}
