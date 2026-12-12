package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.google.common.collect.Lists;

public class RPCEWLeave {

    @MessageAction(action = RPCAction.ewLeave, comments = "新远征-离开战场")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "新远征warId")
        public Long warId;
    }

    @MessageAction(action = RPCAction.ewLeave)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCEWLeave.Request innerReq;

        @MessageField(name = "ca", client = false)
        public List<Long> clearAlliBattleTroopIds = Lists.newArrayList();

        @MessageField(name = "cw", client = false)
        public List<Long> clearWatcherTroopIds = Lists.newArrayList();
    }

}
