package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWUpdateUserData {

    @MessageAction(action = RPCAction.swUpdateUserData, comments = "地格争夺-客户端主动同步玩家数据(兵,伤兵,治疗时间等)")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.swUpdateUserData)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "user_data")
        public ViewSWUpdateUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCSWUpdateUserData.Request innerReq;

    }
}
