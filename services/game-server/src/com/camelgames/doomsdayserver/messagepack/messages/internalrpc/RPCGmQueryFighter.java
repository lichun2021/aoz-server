package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCGmQueryFighter {

    @MessageAction(action = RPCAction.gmQueryFighter, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "user_id")
        public Long userId;
    }

    @MessageAction(action = RPCAction.gmQueryFighter, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f_s")
        public List<ViewFighter> fighters = Lists.newArrayList();

        @MessageField(name = "f_s_s")
        public List<ViewFighterSkin> fighterSkins = Lists.newArrayList();
    }
}
