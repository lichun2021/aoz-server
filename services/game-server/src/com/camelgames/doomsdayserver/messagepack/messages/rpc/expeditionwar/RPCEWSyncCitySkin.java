package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;

public class RPCEWSyncCitySkin {

    @MessageAction(action = RPCAction.ewSyncCitySkin, internal = true, comments = "新远征-玩家在游戏服切换皮肤,同步到战斗服")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ewid", client = false, comments = "新远征warId")
        public Long expeditionWarId;
        @MessageField(name = "ce", client = false, comments = "皮肤效果")
        public Integer cityEffect;
        @MessageField(name = "cde", client = false, comments = "挂饰效果")
        public Integer cityDecorationEffect;
        @MessageField(name = "me", client = false, comments = "行军效果")
        public Integer marchEffect;
    }

}
