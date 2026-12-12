package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCUseViceCityPackage {

    @MessageAction(action = RPCAction.useViceCityPackage)
    public static class Request extends RequestMessage {
        @MessageField(name = "user_id")
        public Integer userId;

        @MessageField(name = "gid")
        public Integer gid;
        
        @MessageField(name = "city_gid")
        public Integer cityGid;
    }

    @MessageAction(action = RPCAction.useViceCityPackage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "p")
        public List<Integer> packages = Lists.newArrayList();
    }

}
