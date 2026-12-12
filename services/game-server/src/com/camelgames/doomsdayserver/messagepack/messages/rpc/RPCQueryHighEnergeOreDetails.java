package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryHighEnergeOreDetails {

    @MessageAction(action = RPCAction.queryHighEnergeOreDetails)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", required = true)
        public long nodeId;
    }

    @MessageAction(action = RPCAction.queryHighEnergeOreDetails)
    public static class Response extends ResponseMessage {
        @MessageField(name = "o_lv")
        public Integer openLevel; //-1表示没有解锁任何等级,0表示已经解锁了1级
        @MessageField(name = "t")
        public Integer leftFarmTime; //还剩的采矿时间
        @MessageField(name = "f_lv")
        public Integer farmingLevel; //正在本节点采矿的层级，如果没传表示没有部队在本节点采矿
        @MessageField(name = "f_c")
        public Integer farmedCount; //正在本节点采矿的部队已经采的矿数量

        @MessageField(name = "m_u_lv")
        public Integer marchingUnlockLevel; //正在向该节点进军的解锁部队的目标等级

        @MessageField(name = "m_f_lv")
        public Integer marchingFarmLevel; //正在向该节点进军的采矿部队的目标等级

        @MessageField(name = "i_f")
        public Boolean isFarming; //是否有部队在采集(本节点或者其他节点)


    }

}
