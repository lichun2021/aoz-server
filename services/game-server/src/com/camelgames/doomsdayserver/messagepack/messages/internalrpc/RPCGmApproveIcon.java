package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmApproveIcon {

    @MessageAction(action = RPCAction.gmApproveIcon, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "success_list")
        public List<Long> successList = Lists.newArrayList();

        @MessageField(name = "fail_list")
        public List<Long> failList = Lists.newArrayList();

        @MessageField(name = "ty")
        public Integer type; // 0:头像 1:旗帜
    }

    @MessageAction(action = RPCAction.gmApproveIcon, internal = true)
    public static class Response extends ResponseMessage {
          
    }

}
