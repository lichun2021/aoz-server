package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceWarHospital;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSTWarHospitalHeal {

    @MessageAction(action = RPCAction.STWarHospitalHeal)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "productionsList", required = true, comments = "治疗伤兵列表")
        public List<Integer> productionsList = Lists.newArrayList();

        @MessageField(name = "use_mojo", comments = "是否使用黄金")
        public boolean useMojo = false;

        @MessageField(name = "directComplete", comments = "是否立即完成")
        public boolean directComplete = false;

        @MessageField(name = "r_i", comments = "一键使用的资源道具")
        public List<Integer> resItems = Lists.newArrayList(); // gid,level,count
    }

    @MessageAction(action = RPCAction.STWarHospitalHeal)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "hospital")
        public ViewSpaceWarHospital hospital;

    }
}
