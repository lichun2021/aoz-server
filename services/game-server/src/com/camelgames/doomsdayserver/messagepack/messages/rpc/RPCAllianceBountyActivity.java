package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyUserCrossRankConf;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyActivity {
    
    @MessageAction(action = RPCAction.allianceBountyActivity)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyActivity)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "m_m", comments = "参与活动的联盟所需最低人数")
        public int minMembers;
        
        @MessageField(name = "t_s", comments = "距活动开始的时间，单位秒")
        public long timeToStart;
        
        @MessageField(name = "b_s", comments = "联盟绑定的状态，-1=无联盟  0=正常绑定  1=活动开始时已绑定但现在无联盟  2=活动开始时已绑定但现在处于其他盟")
        public int boundStatus;
        
        @MessageField(name="m_s", comments = "匹配的状态，-1=匹配失败，不能参加本次活动  0=正在匹配  1=匹配成功")
        public int matchStatus;
        
        @MessageField(name = "a_s_n", comments = "绑定的联盟缩写，没有则为空字符串")
        public String allianceShortName;
        
        @MessageField(name = "a_n", comments = "绑定的联盟名称，没有则为空字符串")
        public String allianceName;
        
        @MessageField(name = "rwd", comments = "奖励")
        public List<AllianceBountyUserCrossRankConf> rewards;
        
        @MessageField(name = "m_r", comments = "上榜的最低排名")
        public int minGroupRank;
        
        @MessageField(name = "m_b", comments = "上榜的最低赏金")
        public int minBounty;
        
        @MessageField(name = "ma_num", comments = "几个盟分在一组")
        public int matchAllianceNumber;
        
        @MessageField(name = "r_t", comments = "是否可领奖的状态码，0=无奖励可领，1=只有个人赏金有奖励，2=赏金任务有奖励，或者均有奖励")
        public int rewardTips;
        
        @MessageField(name = "g", comments = "是否进行了新手引导")
        public boolean guided;
        
        @MessageField(name = "cur", comments = "是否有正在进行的任务")
        public boolean isCurrentMission;
        
        @MessageField(name = "act_d", comments = "联盟的活跃天数要求")
        public int activeDays;
        
        @MessageField(name = "act_u", comments = "联盟的活跃人数要求")
        public int activeUsers;
        
        @MessageField(name="cnt", comments = "今天可接任务的次数")
        public int count;
        
        @MessageField(name = "thm", comments = "活动配置的主题")
        public int theme;
    }
}
