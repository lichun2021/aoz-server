package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
 
public class RPCSendBackRally {
    @MessageAction(action = RPCAction.sendBackRally , comments = "遣返集结部队")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "troopId", required = true)
        public Long troopId;
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
    }
    
    @MessageAction(action = RPCAction.sendBackRally)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSendBackRally.Request innerReq;
    }
}
