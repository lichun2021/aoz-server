package com.camelgames.robot.fsm2.model.fsm.event.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetAllianceRecord;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserSwQueryRecord extends UserCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        user.getTcp().sendMessage(this, new RPCSWGetAllianceRecord.Request());
    }
}
