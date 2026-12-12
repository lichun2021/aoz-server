package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCGmCheckNewUserCount {
    @MessageAction(action = RPCAction.gmCheckNewUserCount, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "c_count")
        public int checkCount;
        @MessageField(name = "c_time")
        public int checkTime;       
       }
    @MessageAction(action = RPCAction.gmCheckNewUserCount, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t")
        public int totalCount;
        @MessageField(name = "vt")
        public int validCount;
        @MessageField(name = "advert")
        public int advert;
        @MessageField(name = "cs")
        public boolean checkStataus; 
        @MessageField(name = "nu")
        public int newUsers;
        @MessageField(name = "avt")
        public int allValidCount;
    }
}
