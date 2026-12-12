package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetViceCityPackage {

    @MessageAction(action = RPCAction.getViceCityPackage)
    public static class Request extends RequestMessage {
        @MessageField(name = "c_gid")
        public Integer cityGid;
    }

    @MessageAction(action = RPCAction.getViceCityPackage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "p")
        public List<Integer> packages = Lists.newArrayList();
    }

}
