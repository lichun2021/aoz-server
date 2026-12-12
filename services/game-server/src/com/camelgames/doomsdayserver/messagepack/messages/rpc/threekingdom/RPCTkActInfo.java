package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarField;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkActInfo {
    @MessageAction(action = RPCAction.tkActInfo, comments = "查询主面板数据")
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.tkActInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "st", comments = "状态 1.初赛展示 ;2-6 小组赛五天 ;积分赛6天,13.决赛结算;14结束")
        public Integer tkStatus;

        @MessageField(name = "tl", comments = "初赛活或决赛倒计时")
        public Long timeLeft;

        @MessageField(name = "stl", comments = "小阶段倒计时")
        public Long stageTimeLeft;

        @MessageField(name = "a_s", comments = "联盟积分")
        public Integer alliScore;

        @MessageField(name = "a_r", comments = "联盟排名")
        public Integer alliRank;

        @MessageField(name = "j_w", comments = "本次是否有资格参战")
        public Boolean joinWar;

        @MessageField(name = "j_p", comments = "是否参加了初赛")
        public Boolean joinPre;

        @MessageField(name = "g_id")
        public int groupId;

        @MessageField(name = "co_l", comments = "0:王国前3名必进入初赛池子1:参与城堡等级 2:入盟时间 3:初赛分组 4:总联盟数 5:侦察花费钻石,6:初赛共几轮,7:上阵人数限制,8:单个小据点得分," +
                "9:玩家翻开空据点所得个人荣耀,10攻破州岛得分,11:州岛被攻破扣除积分, 12:当前小组的服个数")
        public List<Integer> constantList = Lists.newArrayList();

        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "is_stl")
        public Boolean isSettle;
        
        @MessageField(name = "d_r_c")
        public Integer donateRewardCount;
        
        @MessageField(name = "s_tck")
        public String scoreTicker;

        @MessageField(name = "k_tck")
        public String killTicker;

        @MessageField(name = "hvf")
        public ViewTkWarField vf = new ViewTkWarField();

        @MessageField(name = "h_t_c_r", comments = "探宝消耗道具")
        public Integer huntTreasureConsumeItemNum;

        @MessageField(name = "i_h_t_c", comments = "是否已经完成了")
        public Boolean isHuntTreasureComplete;

        @MessageField(name = "d_c", comments = "破坏次数")
        public Integer destroyCount;

        @MessageField(name = "ci")
        public Boolean canInspire;


        @MessageField(name = "i_p", comments = "布防时增幅等级")
        public Integer buffProgress;

        @MessageField(name = "d_t", comments = "布防红点")
        public Boolean defendTips;

        @MessageField(name = "i_c", comments = "充能花费")
        public Integer inspireCost;
        
        @MessageField(name = "f_log", comments = "战场快报红点")
        public Boolean fightLogTip;
    }
}
