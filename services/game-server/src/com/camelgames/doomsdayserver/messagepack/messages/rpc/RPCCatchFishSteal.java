package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishSteal {

    @MessageAction(action = RPCAction.catchFishSteal)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "aid", client = false)
        public long aid;
        @MessageField(name = "g_id", client = false)
        public int groupId;
        @MessageField(name = "i", client = false)
        public ViewCatchFishRank viewUserInfo;
        @MessageField(name = "s_u_id", comments = "偷此玩家的鱼")
        public long stealUserId;
    }
    
    @MessageAction(action = RPCAction.catchFishSteal)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "v_f_l", comments = "本次偷鱼结果")
        public List<ViewFishInfo> viewFishList;
        @MessageField(name = "a_s", comments = "本次获得积分")
        public int addScore;
        @MessageField(name = "s", comments = "最新总积分")
        public int score;
        @MessageField(name = "f_i_c_l", client = false, comments = "本次偷鱼结果.gid,count,gid,count")
        public List<Integer> fishIdCountList;
        @MessageField(name = "f_l", client = false, comments = "最新图鉴")
        public List<Integer> fishList;
        @MessageField(name = "s_u_s", client = false, comments = "被偷的玩家最新总积分")
        public int stealUserScore;
        @MessageField(name = "r", client = false)
        public RPCCatchFishSteal.Request request;
    }
}
