package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarTicker {

    @MessageAction(action = RPCAction.valleyWarTicker, comments = "跑马灯")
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
        @MessageField(name = "s5", client = false)
        public List<Long> tickerUserIds = Lists.newArrayList();
    }

}
