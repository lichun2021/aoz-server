package com.camelgames.robot.fsm2.model.fsm.event.unrivaledmonthlyactivity;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;
import com.camelgames.robot.fsm2.model.fsm.event.SysCommand;

import java.util.Map;

public class SysStartUnrivaledMonthlyActivity extends SysCommand {

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(SysData sysData, ActorRef sysRef) {
        for (Map.Entry<Long, ActorRef> user : sysData.getUsers().entrySet()) {
            sysData.addRequestCount(user.getKey(), 1);
            user.getValue().tell(new UserStartUnrivaledMonthlyActivity(), sysRef);
        }
    }
}
