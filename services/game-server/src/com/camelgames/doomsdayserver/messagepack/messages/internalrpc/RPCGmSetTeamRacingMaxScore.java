package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmSetTeamRacingMaxScore {
    @MessageAction(action = RPCAction.gmSetTeamRacingMaxScore, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u", comments = "用户Id")
        public long userId; //被修改Id

        @MessageField(name = "s", comments = "被设置的积分")
        public long score;
    }

    @MessageAction(action = RPCAction.gmSetTeamRacingMaxScore)
    public static class Response extends ResponseMessage {
        @MessageField(name = "suc", comments = "是否成功加上积分")
        public Boolean success;

        @MessageField(name = "msg", comments = "返回的信息")
        public String message;
    }


}
