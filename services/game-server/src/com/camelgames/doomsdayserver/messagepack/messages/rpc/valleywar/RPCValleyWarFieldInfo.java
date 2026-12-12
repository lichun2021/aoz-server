package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewFormation;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarFieldInfo {

    @MessageAction(action = RPCAction.valleyWarFieldInfo, comments = "战场信息")
    public static class Request extends RequestMessage {
        
        @MessageField(name = "war_id")
        public long warId ; 
        
    }

    @MessageAction(action = RPCAction.valleyWarFieldInfo)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "l")
        public List<ViewFormation> list = Lists.newArrayList();
        
        @MessageField(name = "c_soldiers", comments = "当前士兵")
        public List<Integer> curSoldiers;
        
        @MessageField(name = "k_soldiers", comments = "击杀士兵")
        public List<Integer> killSoldiers;
        
        @MessageField(name = "a_soldiers", comments = "所有的士兵")
        public List<Integer> allSoldiers;

        @MessageField(name = "spy_count", comments = "侦察次数")
        public int spyCount;

        @MessageField(name = "att_node_id", comments = "进攻节点")
        public int attNodeId;

        @MessageField(name = "spy_t_t", comments = "侦察次数")
        public int spyTotalTimes;

        @MessageField(name = "p_l", comments = "神兽")
        public List<String> petList;

        @MessageField(name = "i_l_c", comments = "道具剩余使用次数")
        public List<Integer> itemLeftCount;

        @MessageField(name = "n_n", comments = "参战成员数量")
        public int memberNumeber;
        
        @MessageField(name = "ins" , comments = "鼓舞信息")
        public Integer inspire;
        
        @MessageField(name = "buff_l")
        public List<Integer> buffList;
        
        @MessageField(name = "power")
        public Integer power;
        
    }
}
