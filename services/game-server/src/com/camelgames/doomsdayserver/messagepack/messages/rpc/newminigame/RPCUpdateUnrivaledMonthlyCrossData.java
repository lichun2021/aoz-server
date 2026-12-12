package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateUnrivaledMonthlyCrossData {

    @MessageAction(action = RPCAction.updateUnrivaledMonthlyCrossData)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "view")
        public ViewUnrivaledMonthlyActivityRank view;

        @MessageField(name = "a_id")
        public long activityId;

        @MessageField(name = "g_id")
        public int groupId;
    }

    @MessageAction(action = RPCAction.updateUnrivaledMonthlyCrossData)
    public static class Response extends CrossResponseMessage {

    }
}
