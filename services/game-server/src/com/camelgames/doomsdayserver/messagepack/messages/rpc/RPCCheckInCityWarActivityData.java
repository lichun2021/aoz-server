package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckInCityWarActivityData {

    @MessageAction(action = RPCAction.checkInCityWarData)
    public static class Request extends RequestMessage {
        @MessageField(name = "key", comments = "调用战斗开始API服务器返回的随机key")
        public String key;
        @MessageField(name = "s", comments = "json格式的结果字符串")
        public String summary;
        @MessageField(name = "ck", comments = "用加密算法根据key和summary算出来的checksum")
        public String checksum;
    }

}
