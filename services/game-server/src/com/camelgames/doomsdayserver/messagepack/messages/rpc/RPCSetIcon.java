package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetIcon {

    @MessageAction(action = RPCAction.setIcon)
    public static class Request extends RequestMessage {
        @MessageField(name = "icon")
        public Long icon;

        @MessageField(name = "mojo", required = true)
        public Boolean useMojo = false;
    }

}
