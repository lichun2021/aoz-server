package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryServerSimple {

    @MessageAction(action = RPCAction.queryServerSimple, comments = "新远征-查询服务器数据")
    public static class Request extends RequestMessage {
        @MessageField(name = "server_id")
        public int serverId;

    }

    @MessageAction(action = RPCAction.queryServerSimple)
    public static class Response extends ResponseMessage {
        @MessageField(name = "server_id")
        public ViewEWServerSimple viewServer;
    }

}
