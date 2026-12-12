package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShopin;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCShopinBuy {

    @MessageAction(action = RPCAction.shopinBuy)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.shopinBuy)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public ViewShopin shop;
        @MessageField(name = "c")
        public Integer crit;
        @MessageField(name = "nr")
        public List<Reward> normalRewards;
        @MessageField(name = "er")
        public List<Reward> extraRewards;
    }

}
