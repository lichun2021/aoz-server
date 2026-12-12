package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWLeave {
    @MessageAction(action = RPCAction.rwLeave, comments = "GVG-离开战场")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "GVG warId")
        public Long warId;
    }

    @MessageAction(action = RPCAction.rwLeave)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCRWLeave.Request innerReq;

        @MessageField(name = "ca", client = false)
        public List<Long> clearAlliBattleTroopIds = Lists.newArrayList();

        @MessageField(name = "cw", client = false)
        public List<Long> clearWatcherTroopIds = Lists.newArrayList();
    }
}
