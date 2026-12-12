package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTowerDefenceLevel;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFinishTowerDefenceFight {

    @MessageAction(action = RPCAction.finishTowerDefenceFight)
    public static class Request extends RequestMessage {
        @MessageField(name = "lv")
        public int level;

        @MessageField(name = "key")
        public String key; //调用战斗开始API服务器返回的随机key

        @MessageField(name = "s")
        public String summary; //json格式的结果字符串

        @MessageField(name = "w")
        public boolean win; //是否获胜

        @MessageField(name = "ck")
        public String checksum; //用加密算法根据key和summary算出来的checksum
    }

    @MessageAction(action = RPCAction.finishTowerDefenceFight)
    public static class Response extends ResponseMessage {
        @MessageField(name = "info")
        public ViewTowerDefenceLevel levelInfo;
    }

}
