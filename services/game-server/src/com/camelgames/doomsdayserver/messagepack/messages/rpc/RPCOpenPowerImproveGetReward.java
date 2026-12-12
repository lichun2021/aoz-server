package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCOpenPowerImproveGetReward {
    @MessageAction(action = RPCAction.openPowerImproveGetReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;

        @MessageField(name = "g")
        public int gid;

        @MessageField(name = "s")
        public long score;
    }

}
