package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSWTicker {
    @MessageAction(action = RPCAction.swTicker, internal = true)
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
        public String str5;
        @MessageField(name = "s6", client = false)
        public String str6;
        @MessageField(name = "t_uids",client = false)
        public List<Long> tickerUserIds = Lists.newArrayList();
    }
}
