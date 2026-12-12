package com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame;

import com.camelgames.doomsdayserver.configs.minigame.MiniGameConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCMiniGameConfig {
    @MessageAction(action = RPCAction.miniGameConfig, comments = "小游戏配置")
    public static class Request extends RequestMessage {
        @MessageField(name = "md5", comments = "配置版本号")
        public String md5;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.miniGameConfig)
    public static class Response extends ResponseMessage {
        @MessageField(name = "m_conf")
        public MiniGameConf miniGameConf;

        @MessageField(name = "md5")
        public String md5;

    }
}
