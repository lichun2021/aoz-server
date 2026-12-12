package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRecruitHero {
    @MessageAction(action = RPCAction.recruitHero)
    public static class Request extends RequestMessage {
        @MessageField(name = "c")
        public boolean commonRecruit;

        @MessageField(name = "m")
        public boolean multiRecruit;
    }

    @MessageAction(action = RPCAction.recruitHero)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
    }
}
