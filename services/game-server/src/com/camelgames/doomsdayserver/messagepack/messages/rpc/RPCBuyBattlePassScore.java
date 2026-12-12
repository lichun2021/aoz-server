package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuyBattlePassScore {

    @MessageAction(action = RPCAction.buyBattlePassScore)
    public static class Request extends RequestMessage {
        @MessageField(name = "id") //活动的id
        public long id;

        @MessageField(name = "lv") //需要购买到的等级
        public int level;

    }

    @MessageAction(action = RPCAction.buyBattlePassScore)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s") //购买以后的新积分
        public Integer score;

    }

}
