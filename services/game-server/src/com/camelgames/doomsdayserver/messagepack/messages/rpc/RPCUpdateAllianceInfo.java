package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateAllianceInfo {
    @MessageAction(action = RPCAction.updateAllianceInfo)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "s_name")
        public String shortName;
        @MessageField(name = "announce")
        public String announcement;
        @MessageField(name = "verify")
        public Boolean needVerify;
        @MessageField(name = "lang")
        public Integer language;
        @MessageField(name = "min_p")
        public Long minPower;
        @MessageField(name = "min_ul")
        public Integer minUserLevel;
        @MessageField(name = "min_cl")
        public Integer minCityLevel;
    }
    
    @MessageAction(action = RPCAction.updateAllianceInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "st")
        public Boolean status; // true:没问题，可更新 false:被拦截，需进一步人工审核
    }
    
}
