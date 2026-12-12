package com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCFightMiniGame {
    @MessageAction(action = RPCAction.fightMiniGame, comments = "挑战小游戏关卡")
    public static class Request extends RequestMessage {

        @MessageField(name = "lv", comments = "关卡Gid")
        public Integer lv;

        @MessageField(name = "d", comments = "关卡难度")
        public Integer star;

        @MessageField(name = "w", comments = "是否胜利")
        public boolean win;

        @MessageField(name = "key", comments = "通关时间")
        public String key;
    }

    @MessageAction(action = RPCAction.fightMiniGame)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

    }
}
