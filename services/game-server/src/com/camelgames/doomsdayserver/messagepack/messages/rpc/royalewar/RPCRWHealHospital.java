package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWHealHospital {
    @MessageAction(action = RPCAction.rwHealHospital, comments = "GVG治疗伤兵")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "soldiers", comments = "治疗士兵")
        public List<Integer> soldiers;
        @MessageField(name = "directComplete", comments = "是否立即完成")
        public boolean directComplete = false;
        @MessageField(name = "useMojo", comments = "是否适用钻石")
        public boolean useMojo = false;

        @MessageField(name = "finish_time", client = false, comments = "治疗完成时间")
        public Integer finishTime;

        @MessageField(name = "cost", client = false, comments = "治疗消耗道具,用于校验")
        public List<Integer> costs = Lists.newArrayList();

        @MessageField(name = "c_m", client = false, comments = "玩家当前钻石,用于战斗服务器数据验证")
        public Integer currentMojo; // 玩家当前钻石,用于盟战服务器数据验证

        @MessageField(name = "h_t", comments = "治疗伤兵类型 0/nil:正常治疗, 1:第三阶段一分钟以内治疗")
        public Integer healType;
    }

    @MessageAction(action = RPCAction.rwHealHospital)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCRWHealHospital.Request innerReq;
        @MessageField(name = "user_data", client = false)
        public ViewRWUpdateUserData userData;
        @MessageField(name = "rtsut")
        public Integer realmTaskSpeedUpTime;
        @MessageField(name = "rths")
        public List<Integer> realmTaskHealSoldier;
        @MessageField(name = "isp", client = false)
        public Boolean inS3Protection;
    }
}
