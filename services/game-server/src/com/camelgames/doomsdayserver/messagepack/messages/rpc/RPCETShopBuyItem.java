package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyShop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCETShopBuyItem {
    @MessageAction(action = RPCAction.etShopBuyItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public int stageId;
        @MessageField(name = "n")
        public int nodeId;
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "c")
        public int count;
    }

    @MessageAction(action = RPCAction.etShopBuyItem)
    public static class Response extends ResponseMessage {
        @MessageField(name = "shop")
        public List<ViewEmergencyShop> shop;
        @MessageField(name = "items")
        public List<Reward> items;
    }
}
