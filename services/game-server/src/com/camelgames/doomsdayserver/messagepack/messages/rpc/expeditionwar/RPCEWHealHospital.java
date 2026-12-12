package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;
import com.google.common.collect.Lists;

public class RPCEWHealHospital {
    @MessageAction(action = RPCAction.ewHealHospital, comments = "新远征治疗伤兵")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "soldiers", comments = "治疗士兵")
        public List<Integer> soldiers;
        @MessageField(name = "directComplete", comments = "是否立即完成")
        public boolean directComplete = false;
        @MessageField(name = "useMojo", comments = "是否适用钻石")
        public boolean useMojo = false;

        @MessageField(name = "use_time", client = false, comments = "治疗时间")
        public Integer useTime;

        @MessageField(name = "cost", client = false, comments = "治疗消耗道具,用于校验")
        public List<Integer> costs = Lists.newArrayList();

        @MessageField(name = "total_mojo", client = false, comments = "玩家当前总钻石,用于校验")
        public Integer totalMojo = 0;
    }

    @MessageAction(action = RPCAction.ewHealHospital)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCEWHealHospital.Request innerReq;
        @MessageField(name = "user_data", client = false)
        public ViewEWUpdateUserData userData;
        @MessageField(name = "rtsut")
        public Integer realmTaskSpeedUpTime;
        @MessageField(name = "rths")
        public List<Integer> realmTaskHealSoldier;
    }

}
