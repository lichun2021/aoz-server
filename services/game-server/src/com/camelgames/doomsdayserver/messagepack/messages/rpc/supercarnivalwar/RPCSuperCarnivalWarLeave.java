package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalWarLeave {

    @MessageAction(action = RPCAction.superCarnivalWarLeave, comments = "跨服激战-退出战场,飞回原服,客户端消息")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.superCarnivalWarLeave)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSuperCarnivalWarLeave.Request innerReq;
    }

}
