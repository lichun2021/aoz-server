package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWHospitalHarvest {
    @MessageAction(action = RPCAction.rwHospitalHarvest, comments = "GVG治疗伤兵")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.rwHospitalHarvest)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCRWHospitalHarvest.Request innerReq;
        @MessageField(name = "user_data", client = false)
        public ViewRWUpdateUserData userData;
    }
}
