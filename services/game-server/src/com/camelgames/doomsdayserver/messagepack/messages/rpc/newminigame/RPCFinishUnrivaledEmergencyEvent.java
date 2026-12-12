package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledEmergencyReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCFinishUnrivaledEmergencyEvent {

    @MessageAction(action = RPCAction.finishUnrivaledEmergencyEvent)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.finishUnrivaledEmergencyEvent)
    public static class Response extends ResponseMessage {

        @MessageField(name = "e_s")
        public int eventStatus;

        @MessageField(name = "n_r_t")
        public Long nextRefreshTime;

        @MessageField(name = "l_c")
        public int leftCount;

        @MessageField(name = "a_e")
        public List<ViewUnrivaledEmergencyEvent> allEvents = Lists.newArrayList();

        @MessageField(name = "a_r")
        public List<ViewUnrivaledEmergencyReward> allRewards = Lists.newArrayList();
    }
}
