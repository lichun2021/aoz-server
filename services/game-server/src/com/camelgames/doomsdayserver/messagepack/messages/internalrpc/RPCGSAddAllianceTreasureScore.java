package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGSAddAllianceTreasureScore {
    
    @MessageAction(action = RPCAction.gsAddAllianceTreasureScore)
    public static class Request extends RequestMessage {
        @MessageField(name="uid", comments="加积分的uid")
        public Long userId; 
        
        @MessageField(name="sc", comments="加的积分")
        public Integer addScore;
    }
    
    @MessageAction(action = RPCAction.gsAddAllianceTreasureScore)
    public static class Response extends ResponseMessage {
        @MessageField(name="suc", comments="是否成功加上积分")
        public Boolean success;
        
        @MessageField(name="msg", comments="返回的信息")
        public String message;
    }
    
}
