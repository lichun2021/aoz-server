package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBrowsePackageLog {

    @MessageAction(action = RPCAction.browsePackageLog)
    public static class Request extends RequestMessage {
        @MessageField(name = "list")
        public List<Integer> list;
    }
}
