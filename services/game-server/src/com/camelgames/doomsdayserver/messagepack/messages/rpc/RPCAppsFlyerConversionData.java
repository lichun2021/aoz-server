package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAppsFlyerConversionData {
    
    @MessageAction(action = RPCAction.appsFlyerConversionData, comments = "appsFlyer客户端查询的参数")
    public static class Request extends RequestMessage {
        @MessageField(name = "c_d", comments = "客户端传输的数据")
        public String conversionData;
    }
}
