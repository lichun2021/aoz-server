package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserAuctionHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryUserAuctionHistory {

    @MessageAction(action = RPCAction.queryUserAuctionHistory)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryUserAuctionHistory)
    public static class Response extends ResponseMessage {
        @MessageField(name = "his")
        public List<ViewUserAuctionHistory> historys;
    }

}
