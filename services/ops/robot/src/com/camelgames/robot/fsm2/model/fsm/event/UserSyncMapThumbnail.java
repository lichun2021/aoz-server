package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapThumbnail;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;

public class UserSyncMapThumbnail extends UserCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        user.getTcp().sendMessage(this, new RPCSyncMapThumbnail.Request());
    }
}
