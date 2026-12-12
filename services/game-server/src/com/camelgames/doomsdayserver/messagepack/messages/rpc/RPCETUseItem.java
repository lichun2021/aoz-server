package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCETUseItem {
    @MessageAction(action = RPCAction.etUseItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public int gid;
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "v1", comments = "玩家选择的道具参数")
        public Integer val1;
        @MessageField(name = "v2")
        public Integer val2;
    }
    
    @MessageAction(action = RPCAction.etUseItem)
    public static class Response extends ResponseMessage {
        @MessageField(name = "b_g", comments = "buff分组三选一")
        public List<Integer> buffGroups;
        @MessageField(name = "s", comments = "格式:gid,count")
        public List<Integer> rewardSoldiers;
        @MessageField(name = "ns")
        public List<ViewEmergencyNode> nodes = Lists.newArrayList();
        @MessageField(name = "items")
        public List<Reward> items;
        @MessageField(name = "heroSkills")
        public List<Integer> heroSkills;
        @MessageField(name = "eff")
        public List<Integer> effects;
        @MessageField(name = "r_r")
        public List<Reward> randomEventRewards;
        @MessageField(name = "r_r_s", comments = "获得士兵数:扩编/治疗")
        public List<Integer> randomEventRewardSoldiers;
        @MessageField(name = "rand_e_t")
        public Integer randomEventType;
        @MessageField(name = "rand_e_t1")
        public String randomEventText1;
        @MessageField(name = "rand_e_t2")
        public String randomEventText2;
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;
        @MessageField(name = "wounded")
        public List<Integer> wounded;
        @MessageField(name = "fct")
        public Integer finishCureTime;
        @MessageField(name = "mct")
        public Integer minCureTime;
        @MessageField(name = "sct")
        public Integer startCureTime;
    }
}
