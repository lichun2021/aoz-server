package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWStatus;

public class RPCLWQuery {

    @MessageAction(action = RPCAction.lwQuery, comments = "蛮荒-查询主面板数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.lwQuery)
    public static class Response extends ResponseMessage {
        @MessageField(name = "lws")
        public ViewLWStatus legendWarStatus;
        
        @MessageField(name = "c_ll")
        public Integer cityLevelLimit;
    }

}
