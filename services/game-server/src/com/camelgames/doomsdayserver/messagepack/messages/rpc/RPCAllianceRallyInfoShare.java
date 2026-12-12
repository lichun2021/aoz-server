package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceRallyInfoShare {
    
    @MessageAction(action=RPCAction.allianceRallyInfoShare)
    public static class Request extends RequestMessage {
        
        @MessageField(name="id", required = true, comments="troopId, 唯一确定")
        public long tid;
        
        @MessageField(name = "to_x", required = true)
        public int toX;
        
        @MessageField(name = "to_y", required = true)
        public int toY;
        
        @MessageField(name="name", comments="目标名称")
        public String name;
    }
    
    @MessageAction(action=RPCAction.allianceRallyInfoShare)
    public static class Response extends ResponseMessage {
    }
}
