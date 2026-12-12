package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarHieronProtect {

    @MessageAction(action = RPCAction.STWarHieronProtect, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "protect_user_ids")
        public List<Long> protectUserIds = Lists.newArrayList();
    }

}
