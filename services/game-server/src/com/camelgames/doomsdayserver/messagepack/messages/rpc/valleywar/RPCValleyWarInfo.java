package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.valleywar.view.ViewFormation;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyAllianceNode;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyNodeUserInfo;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarField;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarMatchingMap;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarInfo {
    @MessageAction(action = RPCAction.valleyWarInfo, comments = "查询主面板数据")
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.valleyWarInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "vw_sta", comments = "状态 1.初赛展示 ;2-6 小组赛五天 ;7.32强准备;8.32强战斗;9.16强准备;10.16强战斗....17.决赛结算;18结束")
        public Integer valleyWarStatus;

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

        @MessageField(name = "formation", comments = "防守数据")
        public ViewFormation formation;

        @MessageField(name = "n_i", comments = "防守数据")
        public List<ViewValleyNodeUserInfo> nodeInfo = Lists.newArrayList();
        
        @MessageField(name = "a_n", comments = "联盟预设防守节点")
        public List<ViewValleyAllianceNode> allianceNodes = Lists.newArrayList();

        @MessageField(name = "alli_list", comments = "决赛队伍")
        public List<ViewAlliance> proList = Lists.newArrayList();

        @MessageField(name = "j_p", comments = "是否参加了初赛")
        public Boolean joinPre;

        @MessageField(name = "hvf")
        public ViewValleyWarField vf = new ViewValleyWarField();

        @MessageField(name = "map")
        public ViewValleyWarMatchingMap matchingMap = new ViewValleyWarMatchingMap();

        @MessageField(name = "g_id")
        public int groupId;

        @MessageField(name = "co_l", comments = "0:王国前N名进入初赛池子 1:小组赛前N名晋级 2:参与城堡等级 3:入盟时间 4:初赛分组 5:总联盟数 6:侦察花费钻石,7:初赛共几轮,8:上阵人数限制")
        public List<Integer> constantList = Lists.newArrayList();

        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "i_l_c", comments = "防守道具剩余使用次数")
        public List<Integer> itemLeftCount;
        
        @MessageField(name = "is_stl")
        public Boolean isSettle;
        
        @MessageField(name = "d_r_c")
        public Integer donateRewardCount;
        
        @MessageField(name = "s_tck")
        public String scoreTicker;

        @MessageField(name = "k_tck")
        public String killTicker;

    }
}
