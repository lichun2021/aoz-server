package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetMarchTroopInfo {

    @MessageAction(action = RPCAction.getMarchTroopInfo)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "tid")
        public long troopId;
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getMarchTroopInfo)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "slds")
        public List<Integer> soldiers;
        
        @MessageField(name = "inner_req", client = false)
        public RPCGetMarchTroopInfo.Request innerReq;
    }
}
