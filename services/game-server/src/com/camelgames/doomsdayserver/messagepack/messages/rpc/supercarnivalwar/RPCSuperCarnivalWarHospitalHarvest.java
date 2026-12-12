package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalWarHospitalHarvest {

    @MessageAction(action = RPCAction.superCarnivalWarHospitalHarvest, comments = "跨服激战-收获伤兵")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.superCarnivalWarHospitalHarvest, comments = "跨服激战-收获伤兵")
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "hospital")
        public ViewSuperCarnivalWarHospital hospital;

    }

}
