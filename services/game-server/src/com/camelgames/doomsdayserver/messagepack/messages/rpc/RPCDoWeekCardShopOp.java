package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWeekCardShopItem;
import com.google.common.collect.Lists;

public class RPCDoWeekCardShopOp {

    @MessageAction(action = RPCAction.doWeekCardShopOp, comments = "福利VIP月卡操作")
    public static class Request extends RequestMessage {

        @MessageField(name = "o_t", comments = "0:查询 1:购买")
        public int opType; // 0:查询 1:购买

        @MessageField(name = "b_i", comments = "购买的商品ID")
        public Integer buyId;

        @MessageField(name = "b_c", comments = "购买的商品数量")
        public Integer buyCount;

    }

    @MessageAction(action = RPCAction.doWeekCardShopOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "items")
        public List<ViewWeekCardShopItem> items = Lists.newArrayList();

        @MessageField(name = "tl")
        public Integer timeleft;

    }

}
