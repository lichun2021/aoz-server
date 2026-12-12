package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuyInCityWarActivityCount {
    @MessageAction(action = RPCAction.buyInCityWarActivityCount)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.buyInCityWarActivityCount)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f_c", comments = "还剩的战斗次数，如果没有的话需要购买")
        public Integer reaminFightCount;

        @MessageField(name = "r_b_c", comments = "城内站剩余的可购买次数")
        public Integer remainBuyCount;
    }

}
