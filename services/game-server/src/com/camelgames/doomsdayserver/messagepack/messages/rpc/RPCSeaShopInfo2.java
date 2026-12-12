package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSeaBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSeaSellItem2;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSeaShopInfo2 {
    @MessageAction(action = RPCAction.seaShopInfo2)
    public static class Request extends RequestMessage {

        @MessageField(name = "reset")
        public Boolean reset;

    }

    @MessageAction(action = RPCAction.seaShopInfo2)
    public static class Response extends ResponseMessage {

        @MessageField(name = "tl")
        public Integer timeLeft;

        @MessageField(name = "buys")
        public List<ViewSeaBuyItem> buyItems = Lists.newArrayList();

        @MessageField(name = "sells")
        public List<ViewSeaSellItem2> sellItems = Lists.newArrayList();

        @MessageField(name = "reset_mojo")
        public Integer resetMojo;

        @MessageField(name = "lrt")
        public Integer leftRefreshTimes;

    }

}
