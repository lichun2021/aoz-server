package com.camelgames.doomsdayserver.messagepack.messages.rpc.monopoly;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyMap;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyStage;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCMonopolyQuery {
    @MessageAction(action = RPCAction.monopolyQuery)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.monopolyQuery)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t", comments = "当前圈数")
        public int turn;
        @MessageField(name = "n", comments = "所在位置")
        public int nodeId;
        @MessageField(name = "t_r", comments = "每圈结算奖励")
        public List<List<Reward>> turnRewards = Lists.newArrayList();
        @MessageField(name = "shop_s", comments = "商店积分")
        public int score;
        @MessageField(name = "nd_s")
        public int normalDiceScore;
        @MessageField(name = "sd_s")
        public int seniorDiceScore;
        @MessageField(name = "map")
        public ViewMonopolyMap map;
        @MessageField(name = "tasks")
        public List<ViewMonopolyTask> tasks;
        @MessageField(name = "buff", comments = "gid,count,...")
        public List<Integer> buff;
        @MessageField(name = "gp_r")
        public String grandPrizeRes;
        @MessageField(name = "gp_id")
        public Integer grandPrizeGid;
        @MessageField(name = "stgs")
        public List<ViewMonopolyStage> stages;

    }
}
