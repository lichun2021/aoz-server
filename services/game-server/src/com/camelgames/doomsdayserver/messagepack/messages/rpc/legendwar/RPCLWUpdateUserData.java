package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWUpdateUserData;

public class RPCLWUpdateUserData {

    @MessageAction(action = RPCAction.lwUpdateUserData, comments = "蛮荒-客户端主动同步玩家数据(兵,伤兵,治疗时间等)")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.lwUpdateUserData)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "user_data")
        public ViewLWUpdateUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCLWUpdateUserData.Request innerReq;

    }

}
