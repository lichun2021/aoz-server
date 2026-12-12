package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateBanSim {

    @MessageAction(action = RPCAction.updateBanSim)
    public static class Request extends RequestMessage {

        @MessageField(name = "b_m")
        public Integer banSim = 0; // 1:模拟器 0:无模拟器

        @MessageField(name = "b_c")
        public Integer banComputer; // 电脑控制

        @MessageField(name = "licu1")
        public Integer licu1; // licu monitor

    }

}
