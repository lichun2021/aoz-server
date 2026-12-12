package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUseZombiePetSkill {

    @MessageAction(action = RPCAction.useZombiePetSkill, comments = "使用宝宝技能")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "gid", comments = "技能的gid")
        public Integer gid;
        
        @MessageField(name = "pet_gid", comments = "宝宝的gid")
        public Integer petGid;


    }

    @MessageAction(action = RPCAction.useZombiePetSkill)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "r", comments = "使用完技能获得的奖励")
        public List<Reward> rewards;

        @MessageField(name = "s", comments = "使用完技能增加的士兵，格式是gid,count,gid,count,.....")
        public List<Integer> soldiers;

    }

}
