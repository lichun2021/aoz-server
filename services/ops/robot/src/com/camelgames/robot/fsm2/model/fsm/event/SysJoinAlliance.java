package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;

public class SysJoinAlliance extends SysCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(SysData sysData, ActorRef sysRef) {
        for (ActorRef userRef : sysData.getUsers().values()) {
            userRef.tell(new UserJoinAlliance(606995), sysRef);
        }
    }
}
