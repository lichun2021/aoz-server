package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBuff;
import com.google.common.collect.Lists;

public class RPCEWSyncWarBuff {

    @MessageAction(action = RPCAction.ewSyncWarBuff, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "buffs")
        public List<ViewEWBuff> buffs = Lists.newArrayList();
    }

}
