package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;
import com.google.common.collect.Lists;

public class RPCEWSpeedUpHospital {

    @MessageAction(action = RPCAction.ewSpeedUpHospital, comments = "新远征-加速治疗")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "sui", comments = "消耗的治疗道具")
        public List<Integer> speedUpItems; // gid,level,count

        @MessageField(name = "mojo", comments = "是否使用钻石")
        public Boolean useMojo;

        @MessageField(name = "speed_time", client = false, comments = "加速时间")
        public Integer speedTime;

        @MessageField(name = "c_m", client = false, comments = "玩家当前钻石,用于战斗服务器数据验证")
        public Integer currentMojo; // 玩家当前钻石,用于盟战服务器数据验证

        @MessageField(name = "c_c_s", client = false, comments = "玩家当前道具数量,用于战斗服务器数据验证")
        public List<Integer> currentCounts; // 玩家当前道具数量,用于盟战服务器数据验证
    }

    @MessageAction(action = RPCAction.ewSpeedUpHospital)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCEWSpeedUpHospital.Request innerReq;
        @MessageField(name = "user_data", client = false)
        public ViewEWUpdateUserData userData;
        @MessageField(name = "r_c", client = false)
        public List<Integer> realCosts = Lists.newArrayList();
        @MessageField(name = "rtsut")
        public Integer realmTaskSpeedUpTime;
    }

}
