package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAllianceDailyBossStatus {

    @MessageAction(action = RPCAction.queryAllianceDailyBossStatus)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryAllianceDailyBossStatus)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ind")
        public Integer index;

        @MessageField(name = "k_c")
        public Integer killCount;

        @MessageField(name = "m_hp")
        public Long maxHp;

        @MessageField(name = "c_hp")
        public Long currentHp;

        @MessageField(name = "ranks")
        public List<ViewUserSimple> memberRanks;

        // big boss 专用
        @MessageField(name = "b_b_gid", comments = "终极boss gid")
        public Integer bigBossGid;

        @MessageField(name = "b_b_buff", comments = "终极boss buff")
        public List<Integer> bigBossBuff;

        @MessageField(name = "b_b_d_r", comments = "终极boss 伤害奖励")
        public List<ViewActivityRankRewards> bigBossDamageRewards;

        @MessageField(name = "b_b_r_r", comments = "终极boss 排名奖励")
        public List<ViewActivityRankRewards> bigBossRankRewards;

        @MessageField(name = "b_b_ss", comments = "nil,0:1-25boss 1:XX后开启终极巨兽 2:XX后结束终极巨兽")
        public Integer bigBossStatus;

        @MessageField(name = "b_b_tl", comments = "时间")
        public Integer bigBossTimeLeft;

        @MessageField(name = "b_b_fl", comments = "0,nil:不播放动画 1:播放动画")
        public Integer bigBossFirstLook;
    }
}
