package com.camelgames.robot.fsm2.model.fsm.event.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryAlliRank;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserSwQueryAlliRank extends UserCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        user.getTcp().sendMessage(this, new RPCSWQueryAlliRank.Request());
    }
}
