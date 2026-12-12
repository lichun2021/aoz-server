package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAllianceDepotInfo {

    @MessageAction(action = RPCAction.getAllianceDepotInfo)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceDepotInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "res")
        public List<Integer> resource = Lists.newArrayList();
        @MessageField(name = "tax")
        public Integer taxRate;
        @MessageField(name = "territory")
        public Integer territory;
    }

}
