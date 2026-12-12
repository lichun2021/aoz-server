package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;
import com.google.common.collect.Lists;

/**
 * 压秒
 */
public class SysTimedAttack extends SysCommand {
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
            userRef.tell(new UserTimedAttack(562, 583, 0, Lists.newArrayList(33620028,99)), sysRef);
        }
    }
}
