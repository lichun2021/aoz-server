package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceRecharge;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceRecharge {

    @MessageAction(action = RPCAction.getAllianceRecharge)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.getAllianceRecharge)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "l_t")
        public Integer leftTime;
        
        @MessageField(name = "v")
        public List<ViewAllianceRecharge> datas;

    }

}
