package com.camelgames.doomsdayserver.messagepack.messages;

import java.util.Map;
import java.util.UUID;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Maps;

public class RPCCrossCommonResponseSync {

    @MessageAction(action = RPCAction.crossCommonResponseSync)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "s_d")
        public Map<String, byte[]> syncDatas = Maps.newHashMap();

        @MessageField(name = "uuid")
        public String uuid = UUID.randomUUID().toString();
    }
}
