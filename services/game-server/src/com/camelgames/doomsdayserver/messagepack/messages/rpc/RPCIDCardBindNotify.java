package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewIDCardBindNotify;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCIDCardBindNotify {
    @MessageAction(action = RPCAction.idCardBindNotify)
    public static class Response extends ResponseMessage {
        @MessageField(name = "noti")
        public ViewIDCardBindNotify noti;
    }

}
