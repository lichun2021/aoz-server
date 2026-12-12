package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class SysTestUserLoginSSO extends SysCommand {

    public final Logger log = LoggerFactory.getLogger(SysTestUserLoginSSO.class);
    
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
            user.getValue().tell(new UserLogin(), sysRef);
        }
        log.info("SysTestUserLoginSSO exec end.");
    }

}
