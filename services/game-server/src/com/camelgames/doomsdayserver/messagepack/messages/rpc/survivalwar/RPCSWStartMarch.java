package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSWStartMarch {

    @MessageAction(action = RPCAction.swStartMarch, comments = "地格争夺-行军")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "warId")
        public Long warId;
        @MessageField(name = "cate", comments = "行军类型")
        public Integer cate;
        @MessageField(name = "soldiers",  comments = "派出士兵")
        public List<Integer> soldiers;
        @MessageField(name = "to_nid", comments = "目标点nodeId")
        public long toNodeId;
        @MessageField(name = "m_s", client = false, comments = "行军时间")
        public float marchSpeed;
        @MessageField(name = "m_t", client = false, comments = "单只部队出兵上限")
        public Integer maxSoliderNum;
        @MessageField(name = "m_r", client = false, comments = "打怪速度加成")
        public float marchPveRate;
        @MessageField(name = "po", client = false, comments = "部队战力")
        public Integer power;
        @MessageField(name = "f_id")
        public Long fighterId;
        
        @MessageField(name = "item_gid", comments = "使用道具，地格扩编可用多个")
        public List<Integer> itemGids;

    }

    @MessageAction(action = RPCAction.swStartMarch)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSWStartMarch.Request innerReq;
    }

}
