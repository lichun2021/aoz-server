package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

// 捕鱼
public class RPCCatchFishCatchGetReward {

    @MessageAction(action = RPCAction.catchFishCatchGetReward)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "d", comments = "渔网中心与鱼群中心的距离")
        public int distance;
        @MessageField(name = "t", comments = "1:抽一次，10:抽十次")
        public int type;
        @MessageField(name = "aid", client = false)
        public long aid;
        @MessageField(name = "gid", client = false)
        public int groupId;
        @MessageField(name = "c", client = false)
        public int count;
        @MessageField(name = "i", client = false)
        public ViewCatchFishRank viewUserInfo;
        //服务器随机出结果，发给中心服处理排行榜，中心服返回游戏服后用于处理成就和图鉴
        @MessageField(name = "r", comments = "捕鱼结果", client = false)
        public List<Integer> fishIdList;
        @MessageField(name = "t_s", comments = "保底结果", client = false)
        public List<Integer> catchCntTotalList;
        @MessageField(name = "test", comments = "测试接口", client = false)
        public boolean test;
    }
    
    @MessageAction(action = RPCAction.catchFishCatchGetReward)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "e")
        public int exp;
        @MessageField(name = "m_e")
        public int maxExp;
        @MessageField(name = "s", comments = "最新的总分")
        public int score;
        @MessageField(name = "f", comments = "本次消耗的饵料数量")
        public int food;
        @MessageField(name = "add", comments = "本次获得的积分")
        public int addScore;
        @MessageField(name = "args", comments = "保底提示用的参数")
        public List<Integer> args;
        @MessageField(name = "f_list")
        public List<ViewFishInfo> fishList;
        @MessageField(name = "req", client = false)
        public RPCCatchFishCatchGetReward.Request request;
        @MessageField(name = "t_f_l", client = false)
        public List<Integer> totalFishList;
    }
}
