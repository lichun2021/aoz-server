package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.RobotSystem;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;

// 获取状态机当前的状态
public class SysGetState extends SysCommand {

    public RobotSystem.SysState state = null;

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(SysData sysData, ActorRef sysRef) {
        this.state = sysData.getState();
    }

    @Override
    public Reply reply(String message) {
        return new Reply(this.getClass(), message, this.state);
    }

    public Reply reply(String message, Class extraCommand, RobotSystem.SysState state) {
        return new Reply(this.getClass(), extraCommand, message, state);
    }
}
