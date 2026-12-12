package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCLWStartMarch {

    @MessageAction(action = RPCAction.lwStartMarch, comments = "蛮荒-行军")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "蛮荒warId")
        public Long warId;
        @MessageField(name = "cate", client = false, comments = "行军类型")
        public Integer cate;
        @MessageField(name = "soldiers", client = false, comments = "派出士兵")
        public List<Integer> soldiers;
        @MessageField(name = "f_id", client = false, comments = "战机id")
        public Long fighterGameId;
        @MessageField(name = "to_x", client = false, comments = "目标点x")
        public int toX;
        @MessageField(name = "to_y", client = false, comments = "目标点y")
        public int toY;
        @MessageField(name = "r_d", client = false, comments = "集结时间")
        public Integer rallyDuration;
        @MessageField(name = "r_tid", client = false, comments = "集结发起人的部队id")
        public Long rallyLeaderTroopId;
        @MessageField(name = "m_s", client = false, comments = "行军时间")
        public float marchSpeed;
        @MessageField(name = "m_t", client = false, comments = "单只部队出兵上限")
        public Integer maxSoliderNum;
        @MessageField(name = "m_r", client = false, comments = "打怪速度加成")
        public float marchPveRate;
        @MessageField(name = "po", client = false, comments = "部队战力")
        public Integer power;
    }

    @MessageAction(action = RPCAction.lwStartMarch)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCLWStartMarch.Request innerReq;
    }

}
