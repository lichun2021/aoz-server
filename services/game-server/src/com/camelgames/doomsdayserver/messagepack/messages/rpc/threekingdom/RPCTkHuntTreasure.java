package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureDataMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTkHuntTreasure {
    @MessageAction(action = RPCAction.tkHuntTreasure)
    public static class Request extends RequestMessage {
        @MessageField(name = "c_id", comments = "格子Id")
        public Integer cellId;
    }

    @MessageAction(action = RPCAction.tkHuntTreasure)
    public static class Response extends ResponseMessage {

        @MessageField(name = "c_i", comments = "翻出的格子的数据")
        public HuntTreasureDataMessage cellItem;

    }
}
