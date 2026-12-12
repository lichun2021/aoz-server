package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSpeedUpAlliHospital {

    @MessageAction(action = RPCAction.speedUpAlliHospital)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "count")
        public int count;

        @MessageField(name = "level")
        public int level;

        @MessageField(name = "mojo")
        public Boolean useMojo;

        @MessageField(name = "speed_time", client = false)
        public Integer speedTime;

        @MessageField(name = "c_m", client = false)
        public Integer currentMojo; // 玩家当前钻石,用于盟战服务器数据验证

        @MessageField(name = "c_c", client = false)
        public Integer currentCount; // 玩家当前道具数量,用于盟战服务器数据验证
    }

    @MessageAction(action = RPCAction.speedUpAlliHospital)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSpeedUpAlliHospital.Request innerReq;

        @MessageField(name = "real_cost", client = false)
        public List<Integer> cost = Lists.newArrayList();
        
        @MessageField(name = "rtsut")
        public Integer realmTaskSpeedUpTime;
    }

}
