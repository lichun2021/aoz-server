package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalWarJoin {

    @MessageAction(action = RPCAction.superCarnivalWarJoin, comments = "跨服激战-参加战斗(跨服迁城操作)客户端消息")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "x", comments = "目标服目标点x")
        public int x;
        @MessageField(name = "y", comments = "目标服目标点y")
        public int y;
        @MessageField(name = "server_id", comments = "目标服serverId")
        public int serverId;
        @MessageField(name = "um", comments = "是否使用钻石")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.superCarnivalWarJoin)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSuperCarnivalWarJoin.Request innerReq;
    }

}
