package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTitanSkinWear {
    @MessageAction(action = RPCAction.titanSkinWear)
    public static class Request extends RequestMessage {
        @MessageField(name = "s_gid")
        public int skinGid;
        @MessageField(name = "t_type")
        public int titanType;
    }
}
