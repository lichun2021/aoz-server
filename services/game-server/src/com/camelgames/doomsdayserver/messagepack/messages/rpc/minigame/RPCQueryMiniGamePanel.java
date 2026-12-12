package com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewMiniGameTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryMiniGamePanel {
    @MessageAction(action = RPCAction.queryMiniGamePanel, comments = "打开小游戏面板")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryMiniGamePanel)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t")
        public List<ViewMiniGameTask> tasks = Lists.newArrayList();

        @MessageField(name = "lv_star")
        public List<Integer> lvStar;

        @MessageField(name = "c_star")
        public List<Integer> chapterStar;

    }
}
