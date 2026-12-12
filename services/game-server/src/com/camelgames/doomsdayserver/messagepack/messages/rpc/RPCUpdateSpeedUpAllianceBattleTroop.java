package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateSpeedUpAllianceBattleTroop {
    @MessageAction(action = RPCAction.updateSpeedUpAllianceBattleTroop)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "id")
        public long id;
        @MessageField(name = "tleft")
        public Integer timeleft;
        @MessageField(name = "t_t")
        public Integer totalTime;
        @MessageField(name = "at")
        public Long arriveTime;
    }
}
