package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceDailyBossHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAllianceDailyBossHistory {

    @MessageAction(action = RPCAction.getAllianceDailyBossHistory, comments = "巨兽试炼历史记录")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getAllianceDailyBossHistory)
    public static class Response extends ResponseMessage {
        @MessageField(name = "list")
        public List<ViewAllianceDailyBossHistory> list = Lists.newArrayList();
    }

}
