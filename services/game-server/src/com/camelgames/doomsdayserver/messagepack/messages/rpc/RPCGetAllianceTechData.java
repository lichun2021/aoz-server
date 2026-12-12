package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceTechData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceTechData {
    @MessageAction(action = RPCAction.getAllianceTechData)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceTechData)
    public static class Response extends ResponseMessage {
        @MessageField(name = "tec")
        public ViewAllianceTechData techData;
        @MessageField(name = "s")
        public Long score;
        @MessageField(name = "r_tech")
        public Integer recommendTech;
    }
}
