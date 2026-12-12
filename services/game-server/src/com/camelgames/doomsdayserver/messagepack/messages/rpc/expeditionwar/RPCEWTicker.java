package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWTicker {

    @MessageAction(action = RPCAction.ewTicker, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "t1", client = false)
        public Integer tickerType;
        @MessageField(name = "s1", client = false)
        public String str1;
        @MessageField(name = "s2", client = false)
        public String str2;
        @MessageField(name = "s3", client = false)
        public String str3;
        @MessageField(name = "s4", client = false)
        public String str4;
    }

}
