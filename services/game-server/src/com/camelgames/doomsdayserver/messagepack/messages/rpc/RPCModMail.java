package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCModMail {

    @MessageAction(action = RPCAction.modMail)
    public static class Request extends RequestMessage {
        @MessageField(name = "recv")
        public Long receiver;
        @MessageField(name = "cnt")
        public String content;
        @MessageField(name = "vm_id")
        public long vmId;//上一条消息的id,如果这是第一条,则传0
    }

    @MessageAction(action = RPCAction.rewardMail)
    public static class Response extends ResponseMessage {
      
       
    }

}
