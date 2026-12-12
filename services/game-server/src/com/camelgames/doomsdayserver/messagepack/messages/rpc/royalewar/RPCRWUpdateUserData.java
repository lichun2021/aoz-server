package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWUpdateUserData {

    @MessageAction(action = RPCAction.rwUpdateUserData, comments = "GVG-客户端主动同步玩家数据(兵,伤兵,治疗时间等)")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.rwUpdateUserData)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "user_data")
        public ViewRWUpdateUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCRWUpdateUserData.Request innerReq;

    }
}
