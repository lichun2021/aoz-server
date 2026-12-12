package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMarchSpeedPackageInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCOpenMarchSpeedPackage {
    @MessageAction(action = RPCAction.openMarchSpeedPackage)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;
        @MessageField(name = "pid")
        public Long packageId;
    }

    @MessageAction(action = RPCAction.openMarchSpeedPackage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "info")
        public ViewMarchSpeedPackageInfo info;
    }
}
