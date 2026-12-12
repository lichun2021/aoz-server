package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;

public class RPCEWUpdateUserData {

    @MessageAction(action = RPCAction.ewUpdateUserData, comments = "新远征-客户端主动同步玩家数据(兵,伤兵,治疗时间等)")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.ewUpdateUserData)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "user_data")
        public ViewEWUpdateUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCEWUpdateUserData.Request innerReq;

    }

}
