package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarSyncStatus {

    @MessageAction(action = RPCAction.STWarSyncStatus, internal = true)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "warId")
        public Long warId;

        @MessageField(name = "s")
        public Integer status;

    }

}
