package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCStartTowerDefenceFight {

    @MessageAction(action = RPCAction.startTowerDefenceFight)
    public static class Request extends RequestMessage {
        @MessageField(name = "lv")
        public int level;
    }

    @MessageAction(action = RPCAction.startTowerDefenceFight)
    public static class Response extends ResponseMessage {

        @MessageField(name = "key")
        public String key; //用来做数据校验的key
    }

}
