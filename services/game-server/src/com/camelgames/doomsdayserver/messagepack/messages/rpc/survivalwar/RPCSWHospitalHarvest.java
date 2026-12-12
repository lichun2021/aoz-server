package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWHospitalHarvest {
    @MessageAction(action = RPCAction.swHospitalHarvest, comments = "地格收获治疗伤兵")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.swHospitalHarvest)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSWHospitalHarvest.Request innerReq;
        @MessageField(name = "user_data", client = false)
        public ViewSWUpdateUserData userData;
    }
}
