package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingStore;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDoTeamRacingStoreOp {

    @MessageAction(action = RPCAction.doTeamRacingStoreOp, comments = "赛车-商店操作")
    public static class Request extends RequestMessage {

        @MessageField(name = "o_t", comments = "0:查询 1:购买")
        public Integer opType;

        @MessageField(name = "b_i")
        public Integer buyIdx;

        @MessageField(name = "b_c")
        public Integer buyCnt;

    }

    @MessageAction(action = RPCAction.doTeamRacingStoreOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l", comments = "商品列表")
        public List<ViewTeamRacingStore> list = Lists.newArrayList();

        @MessageField(name = "csr", comments = "客户端奖励弹板")
        public List<Reward> clientShowRewards = Lists.newArrayList();

        @MessageField(name = "s", comments = "当前剩余积分")
        public Long leftScore;

        @MessageField(name = "t", comments = "总积分")
        public long totalScore;

        @MessageField(name = "ml", comments = "最高等级")
        public long maxLvl;

    }

}
