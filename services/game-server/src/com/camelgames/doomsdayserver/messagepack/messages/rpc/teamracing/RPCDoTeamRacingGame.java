package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamScoreRwd;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDoTeamRacingGame {

    @MessageAction(action = RPCAction.doTeamRacingGame, comments = "赛车-挑战")
    public static class Request extends RequestMessage {

        @MessageField(name = "s")
        public long score;

        @MessageField(name = "sum", comments = "json格式的结果字符串")
        public String summary;

        @MessageField(name = "ck", comments = "用加密算法根据key和summary算出来的checksum")
        public String checksum;

        @MessageField(name = "game_key", comments = "调用战斗开始API服务器返回的随机key")
        public String gameKey;
    }

    @MessageAction(action = RPCAction.doTeamRacingGame)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t", comments = "跑完时候的队伍信息")
        public ViewTeamRacingTeam team;

        @MessageField(name = "t_s_r", comments = "队伍积分奖励,当玩家跑出个人最高分时会影响到队伍最高分,此时有数据,没有跑出时此字段为空")
        public List<ViewTeamScoreRwd> teamScoreRwds = Lists.newArrayList();

        @MessageField(name = "cfn", comments = "当前挑战次数")
        public Integer curFightNum;

        @MessageField(name = "rdtt", comments = "用户当前的每日尝试剩余次数")
        public int remainDayTryTimes;

        @MessageField(name = "u_s_t_n", comments = "用户个人积分排名名次数, -1 :没有名次,>0的数:具体名次")
        public int curUserScoreRankNum;

        @MessageField(name = "u_m_s", comments = "用户个人积分最大值,数值>0是用户个人积分上榜了,-1为没有上榜 ")
        public Long curUserMaxScore;
    }

}
