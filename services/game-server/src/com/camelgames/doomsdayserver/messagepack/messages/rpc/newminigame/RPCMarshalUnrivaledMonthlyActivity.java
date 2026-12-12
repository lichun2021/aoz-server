package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCrew;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCMarshalUnrivaledMonthlyActivity {
    @MessageAction(action = RPCAction.marshalUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

        @MessageField(name = "h1_g")
        public Integer hero1Gid;

        @MessageField(name = "h2_g")
        public Integer hero2Gid;

        @MessageField(name = "h3_g")
        public Integer hero3Gid;

        @MessageField(name = "h4_g")
        public Integer hero4Gid;
    }

    @MessageAction(action = RPCAction.marshalUnrivaledMonthlyActivity)
    public static class Response extends ResponseMessage {

        @MessageField(name = "v_c")
        public ViewUnrivaledMonthlyActivityCrew viewCrew;
    }
}
