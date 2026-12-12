package com.camelgames.robot.fsm2.model.fsm.event.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryInfo;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserSwQueryInfo extends UserCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData data) {
        data.getTcp().sendMessage(this, new RPCSWQueryInfo.Request());
    }
}
