package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;

public class RPCLWSyncCitySkin {

    @MessageAction(action = RPCAction.lwSyncCitySkin, internal = true, comments = "蛮荒-玩家在游戏服切换皮肤,同步到战斗服")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        @MessageField(name = "ce", client = false, comments = "皮肤效果")
        public Integer cityEffect;
        @MessageField(name = "cde", client = false, comments = "挂饰效果")
        public Integer cityDecorationEffect;
        @MessageField(name = "me", client = false, comments = "行军效果")
        public Integer marchEffect;
        @MessageField(name = "c_title", client = false, comments = "称号")
        public Integer cityTitle;
        @MessageField(name = "c_box", client = false, comments = "聊天背景")
        public Integer chatBox;
    }

}
