package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCOpenBattlePassChest {

    @MessageAction(action = RPCAction.openBattlePassChest)
    public static class Request extends RequestMessage {
        @MessageField(name = "id") //活动的id
        public long id;

    }

    @MessageAction(action = RPCAction.openBattlePassChest)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

    }

}
