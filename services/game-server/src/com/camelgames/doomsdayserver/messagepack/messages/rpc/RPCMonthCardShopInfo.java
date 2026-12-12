package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSeaBuyItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCMonthCardShopInfo {

    @MessageAction(action = RPCAction.monthcardShopInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.monthcardShopInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewSeaBuyItem> items = Lists.newArrayList();

        @MessageField(name = "lrt")
        public Integer leftRefreshTimes;
    }

}
