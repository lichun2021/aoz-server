package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;

public class SysLunch extends SysCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(SysData sysData, ActorRef sysRef) {

    }
}
