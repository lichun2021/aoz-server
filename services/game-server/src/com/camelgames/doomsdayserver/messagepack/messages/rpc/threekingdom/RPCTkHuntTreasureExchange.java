package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureExchangeDataMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTkHuntTreasureExchange {
    @MessageAction(action = RPCAction.tkHuntTreasureExchange)
    public static class Request extends RequestMessage {

        @MessageField(name = "n", comments = "序列id")
        public Integer number;

        @MessageField(name = "ex_k_n", comments = "换几个钥匙")
        public Integer exchangeKeyNumber;

    }

    @MessageAction(action = RPCAction.tkHuntTreasureExchange)
    public static class Response extends ResponseMessage {

        @MessageField(name = "e_d_s", comments = "兑换数量数据")
        public List<HuntTreasureExchangeDataMessage> exchangeDatas;
    }
}
