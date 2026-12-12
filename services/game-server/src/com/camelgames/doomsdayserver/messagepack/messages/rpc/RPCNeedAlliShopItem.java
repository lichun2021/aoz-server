package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNeedAlliShopItem {

    @MessageAction(action = RPCAction.needAlliShopItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;
        @MessageField(name = "l")
        public Integer level;
    }

}
