package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRedPackageInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetRedPackageInfo {
    @MessageAction(action = RPCAction.getRedPackageInfo)
    public static class Request extends RequestMessage {
        @MessageField(name = "pid")
        public Long packageId;
    }

    @MessageAction(action = RPCAction.getRedPackageInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "info")
        public ViewRedPackageInfo info;
    }
}
