package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAllianceTreasureMilestoneRewardMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAllianceTreasurePersonalRewardMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAllianceTreasureActivity {
    @MessageAction(action=RPCAction.allianceTreasureActivity)
    public static class Request extends RequestMessage {
    }
    
    @MessageAction(action=RPCAction.allianceTreasureActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name="l_t", comments="活动还有多久结束，单位秒")
        public Integer leftTime;
        
        @MessageField(name="st", comments="玩家的绑定状态, 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中,或退盟了没有联盟")
        public Integer status;
        
        @MessageField(name="a_n", comments="联盟名，status=0时代表正常绑定的联盟名，status=3时代表旧绑定的联盟名")
        public String allianceName;
        
        @MessageField(name="a_s_n", comments="联盟缩写，status=0时代表正常绑定的联盟缩写，status=3时代表旧绑定的联盟缩写")
        public String allianceShortName;
        
        @MessageField(name="me", comments="参与联盟寻宝的付费玩家")
        public Integer members;
        
        @MessageField(name="a_st", comments="联盟寻宝的目前等级")
        public Integer allianceStage;
        
        @MessageField(name="bo", comments="积分加成")
        public Double bonus;
        
        @MessageField(name="a_s", comments="联盟寻宝的目前总积分")
        public Long score;
        
        @MessageField(name="p_st", comments="个人奖励的目前阶段")
        public Integer personalStage;
            
        @MessageField(name="p_s", comments="个人奖励的积分")
        public Long personalScore;
        
        @MessageField(name= "m_r", comments="里程碑全部奖励")
        public List<ActivityAllianceTreasureMilestoneRewardMessage> milestoneRewards;
        
        @MessageField(name="p_r", comments="个人充值全部奖励")
        public List<ActivityAllianceTreasurePersonalRewardMessage> personalRewards;
        
        //leftTime<0时，预告界面展示的大奖buff的gid
        @MessageField(name="h_b", comments="联盟主城的加成gid")
        public int hallBoostGid;
        
        @MessageField(name="f_b", comments="联盟旗帜的加成gid")
        public int flagBoostGid;
        
        @MessageField(name="fi", comments="是否第一次点进主界面")
        public Boolean firstAppear;
    }
}

