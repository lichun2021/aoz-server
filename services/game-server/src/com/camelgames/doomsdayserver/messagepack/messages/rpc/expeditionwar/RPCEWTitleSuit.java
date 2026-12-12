package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCEWTitleSuit {

    @MessageAction(action = RPCAction.ewTitleSuit, comments = "新远征-王国称号")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewTitleSuit)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<Integer> list = Lists.newArrayList();

    }

}
