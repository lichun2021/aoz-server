package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewCrossMineNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCViewMineNode {
    @MessageAction(action = RPCAction.cmViewMineNode)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id")
        public long id;

        @MessageField(name = "alliance_id", client = false)
        public long allianceId;

    }

    @MessageAction(action = RPCAction.cmViewMineNode)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "node")
        public ViewCrossMineNode node;

        @MessageField(name = "can_rob") //该节点玩家今日被攻击次数是否达到上限
        public Boolean canRob;

        @MessageField(name = "h_r_c") //当前玩家进攻该节点玩家次数是否达到上限
        public Boolean hasRobCount;

        @MessageField(name = "r_c") //自己当前采集的矿的数量
        public Integer resourceCount;

        @MessageField(name = "self_id") //自己占领的矿的id
        public Long selfMineNodeId;
    }
}
