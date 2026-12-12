package com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCStartMiniGameFight {
    @MessageAction(action = RPCAction.startMiniGameFight)
    public static class Request extends RequestMessage {

        @MessageField(name = "lv", comments = "关卡")
        public Integer lv;
    }

    @MessageAction(action = RPCAction.startMiniGameFight)
    public static class Response extends ResponseMessage {

        @MessageField(name = "key", comments = "用来做数据校验的key")
        public String key;

    }
}
