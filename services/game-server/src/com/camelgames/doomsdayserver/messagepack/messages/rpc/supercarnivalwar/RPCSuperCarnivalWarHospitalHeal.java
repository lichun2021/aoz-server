package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSuperCarnivalWarHospitalHeal {

    @MessageAction(action = RPCAction.superCarnivalWarHospitalHeal, comments = "跨服激战-治疗伤兵")
    public static class Request extends RequestMessage {

        @MessageField(name = "productionsList", required = true, comments = "治疗伤兵列表")
        public List<Integer> productionsList = Lists.newArrayList();

        @MessageField(name = "directComplete", comments = "是否立即完成")
        public boolean directComplete = false;

    }

    @MessageAction(action = RPCAction.superCarnivalWarHospitalHeal)
    public static class Response extends ResponseMessage {

        @MessageField(name = "hospital")
        public ViewSuperCarnivalWarHospital hospital;

    }

}
