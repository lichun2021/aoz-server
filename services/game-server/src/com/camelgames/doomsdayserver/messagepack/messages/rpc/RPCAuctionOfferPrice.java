package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAuctionItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAuctionOfferPrice {

    @MessageAction(action = RPCAction.offerPriceAuctionActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "a_item_id")
        public long auctionItemId;

        @MessageField(name = "price")
        public int offerPrice; //出价
    }

    @MessageAction(action = RPCAction.offerPriceAuctionActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewAuctionItem> items;
    }

}
