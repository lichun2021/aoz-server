package com.camelgames.doomsdayserver.messagepack.messages;

import java.util.UUID;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCAction;

public class RPCCrossForward {
    @MessageAction(action = RPCAction.crossForward)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "act")
        public int action;
        @MessageField(name = "req")
        public byte[] requestData;

        public void setRequest(RequestMessage message) {
            try {
                requestData = MyMessagePack.getInstance().write(message);
                action = message.getAction();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @MessageAction(action = RPCAction.crossForward)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "act")
        public int action;
        @MessageField(name = "resp")
        public byte[] responseData;

        @MessageField(name = "uuid")
        public String uuid = UUID.randomUUID().toString();
    }
}
