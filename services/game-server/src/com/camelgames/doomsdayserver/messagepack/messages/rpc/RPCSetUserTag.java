package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserTag;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetUserTag {

    @MessageAction(action = RPCAction.setUserTag)
    public static class Request extends RequestMessage {
        @MessageField(name = "tags")
        public List<ViewUserTag> tags;
    }

}
