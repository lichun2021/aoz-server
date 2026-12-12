package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuffBuildingInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetBuffBuildingInfo {

    @MessageAction(action = RPCAction.getBuffBuildingInfo)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", required = true)
        public long nodeId;
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getBuffBuildingInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "vfm")
        public ViewBuffBuildingInfo buffBuildingInfo;
    }

}
