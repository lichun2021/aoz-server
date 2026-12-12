package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCNotifyPresidentPackage {

    @MessageAction(action = RPCAction.notifyPresidentPackage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "pid")
        public Long packageId;
        @MessageField(name = "msg")
        public String message;
        @MessageField(name = "usr")
        public ViewUserSimple user;
        @MessageField(name = "pgid")
        public Integer packageGid;
    }
}
