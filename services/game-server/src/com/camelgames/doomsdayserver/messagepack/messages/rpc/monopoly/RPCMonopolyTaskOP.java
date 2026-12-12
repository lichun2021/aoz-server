package com.camelgames.doomsdayserver.messagepack.messages.rpc.monopoly;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyMap;
import com.camelgames.doomsdayserver.messagepack.messages.view.monopoly.ViewMonopolyTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCMonopolyTaskOP {
    @MessageAction(action = RPCAction.monopolyTaskOP)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", comments = "1:领取，2:放弃")
        public int type;
        @MessageField(name = "tids")
        public List<Integer> taskIds;
    }

    @MessageAction(action = RPCAction.monopolyTaskOP)
    public static class Response extends ResponseMessage {
        @MessageField(name = "n_t", comments = "进入下一圈")
        public Boolean nextTurn;
        @MessageField(name = "nid", comments = "前进后所在格子")
        public Integer nodeId;
        @MessageField(name = "map")
        public ViewMonopolyMap map;
        @MessageField(name = "tasks")
        public List<ViewMonopolyTask> tasks;
        @MessageField(name = "t", comments = "当前圈数")
        public Integer turn;
    }
}
