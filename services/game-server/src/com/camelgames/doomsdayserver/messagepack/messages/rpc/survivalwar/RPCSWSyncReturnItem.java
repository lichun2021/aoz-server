package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSWSyncReturnItem {

    @MessageAction(action = RPCAction.swSyncReturnItem, internal = true)
    public static class Response extends CrossResponseMessage {
    	@MessageField(name = "user_items")
        public List<Long> userItems = Lists.newArrayList();
    }

}
