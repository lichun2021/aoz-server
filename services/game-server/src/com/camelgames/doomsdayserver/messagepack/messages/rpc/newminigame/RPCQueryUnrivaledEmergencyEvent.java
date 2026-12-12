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

public class RPCQueryUnrivaledEmergencyEvent {

    @MessageAction(action = RPCAction.queryUnrivaledEmergencyEvent)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryUnrivaledEmergencyEvent)
    public static class Response extends ResponseMessage {

        @MessageField(name = "e_s")
        public int eventStatus;

        @MessageField(name = "l_c")
        public int leftCount;

        @MessageField(name = "t_c")
        public int totalCount;

        @MessageField(name = "n_r_t")
        public Long nextRefreshTime;

        @MessageField(name = "c_e_id")
        public Integer currentEventId;

        @MessageField(name = "a_e")
        public List<ViewUnrivaledEmergencyEvent> allEvents = Lists.newArrayList();

        @MessageField(name = "a_r")
        public List<ViewUnrivaledEmergencyReward> allRewards = Lists.newArrayList();

    }
}
