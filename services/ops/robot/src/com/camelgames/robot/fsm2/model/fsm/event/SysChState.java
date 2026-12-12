package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.RobotSystem;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;

// 修改状态机的状态
public class SysChState extends SysCommand {

    private RobotSystem.SysState state;

    public SysChState(RobotSystem.SysState target) {
        this.state = target;
    }

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(SysData sysData, ActorRef sysRef) {
        sysRef.tell(this, sysRef);
    }
}
