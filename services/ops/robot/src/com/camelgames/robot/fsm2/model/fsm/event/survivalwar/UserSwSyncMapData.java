package com.camelgames.robot.fsm2.model.fsm.event.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserSwSyncMapData extends UserCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCSWSyncMapData.Request request = new RPCSWSyncMapData.Request();
        
        user.getTcp().sendMessage(this, request);
    }
}
