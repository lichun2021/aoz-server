package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateHuaWeiToken {

    @MessageAction(action = RPCAction.updateHuaWeiToken, comments = "更新华为token")
    public static class Request extends RequestMessage {
        @MessageField(name = "user_id")
        public Long userId;

        @MessageField(name = "huawei")
        public String huaWeiToken;
    }
}
