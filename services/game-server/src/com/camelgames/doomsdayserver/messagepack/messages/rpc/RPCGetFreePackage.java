package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetFreePackage {
    @MessageAction(action = RPCAction.getFreePackage)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", comments = "礼包支付的gid")
        public int gid;
    }

    @MessageAction(action = RPCAction.getFreePackage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "m", comments = "礼包奖励的mojo")
        public int mojo;

        @MessageField(name = "r", comments = "礼包奖励的道具")
        public List<Reward> rewards;
    }
}
