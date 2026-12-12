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

import java.util.List;

public class RPCMonopolyRoll {
    @MessageAction(action = RPCAction.monopolyRoll)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", comments = "1:普通，2:高级")
        public int type;
        @MessageField(name = "n", comments = "高级骰子选取点数")
        public Integer number;
    }

    @MessageAction(action = RPCAction.monopolyRoll)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_n")
        public int rollNumber;
        @MessageField(name = "n", comments = "前进数量")
        public int number;
        @MessageField(name = "nid", comments = "前进后所在格子")
        public int nodeId;
        @MessageField(name = "t", comments = "当前圈数")
        public int turn;
        @MessageField(name = "map")
        public ViewMonopolyMap map;
        @MessageField(name = "n_t", comments = "进入下一圈")
        public Boolean nextTurn;
        @MessageField(name = "shop_s", comments = "商店积分")
        public int score;
        @MessageField(name = "task", comments = "获得任务")
        public ViewMonopolyTask task;
        @MessageField(name = "buff", comments = "gid,count,...")
        public List<Integer> buff;
        @MessageField(name = "stgs")
        public List<ViewMonopolyStage> stages;
        @MessageField(name = "r")
        public List<Reward> rewards;
        @MessageField(name = "tr")
        public List<Reward> turnRewards;
    }
}
