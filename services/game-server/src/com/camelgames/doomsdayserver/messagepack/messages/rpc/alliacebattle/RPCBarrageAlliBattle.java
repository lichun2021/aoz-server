package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCBarrageAlliBattle {

    @MessageAction(action = RPCAction.barrageAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
        @MessageField(name = "t")
        public String text;
    }

    @MessageAction(action = RPCAction.barrageAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "wid", client = false)
        public Long warId;
        @MessageField(name = "t")
        public List<String> texts = Lists.newArrayList();
    }

}
