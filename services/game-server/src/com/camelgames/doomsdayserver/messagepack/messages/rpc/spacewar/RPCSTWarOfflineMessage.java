package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarOfflineMessage {

    @MessageAction(action = RPCAction.STWarOfflineMessage, internal = true)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "l")
        public List<Long> list = Lists.newArrayList();

    }

}
