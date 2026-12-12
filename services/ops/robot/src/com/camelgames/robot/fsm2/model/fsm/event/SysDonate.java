package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;

public class SysDonate extends SysCommand {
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
            userRef.tell(new UserDonate(1, 1), sysRef);
        }
    }
}
