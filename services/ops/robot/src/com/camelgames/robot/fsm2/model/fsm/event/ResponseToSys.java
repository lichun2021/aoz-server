package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.RobotSystem;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;

// 在这里处理玩家FSM返回的消息，主要是用来统计是否都完成了响应，判断能否继续发指令
public class ResponseToSys extends SysCommand {

    private final long userId;
    private boolean hasNextRequest = false;

    public ResponseToSys(long userId) {
        this.userId = userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setHasNextRequest(boolean hasNextRequest) {
        this.hasNextRequest = hasNextRequest;
    }

    public boolean hasNextRequest() {
        return hasNextRequest;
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
        // sysData.addCount(1);
        // if (sysData.isResponseComplete()) {
        //     sysRef.tell(new SysChState(RobotSystem.SysState.run_wait_command), sysRef);
        // }
    }

    @Override
    public Reply reply(String message) {
        return super.reply(message);
    }

    public Reply reply(String message, Class extraCommand) {
        return new Reply(this.getClass(), extraCommand, message);
    }
}
