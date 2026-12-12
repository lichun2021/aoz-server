package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalWarLeaveInternal {

    @MessageAction(action = RPCAction.superCarnivalWarLeaveInternal, internal = true, comments = "跨服激战-退出战场,飞回原服,服务端消息")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.superCarnivalWarLeaveInternal, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSuperCarnivalWarLeaveInternal.Request innerReq;

        @MessageField(name = "abs", client = false)
        public List<Long> allianceBattles;
    }

}
