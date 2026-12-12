package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyStage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCStartUnrivaledMonthlyActivity {

    @MessageAction(action = RPCAction.startUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

        @MessageField(name = "l_i")
        public Integer levelId;

        @MessageField(name = "u_i")
        public List<Integer> useItem = Lists.newArrayList();
    }

    @MessageAction(action = RPCAction.startUnrivaledMonthlyActivity)
    public static class Response extends ResponseMessage {

        @MessageField(name = "k")
        public String key; // 随机生成key

        @MessageField(name = "s_d")
        public ViewUnrivaledMonthlyStage stageData;
    }
}
