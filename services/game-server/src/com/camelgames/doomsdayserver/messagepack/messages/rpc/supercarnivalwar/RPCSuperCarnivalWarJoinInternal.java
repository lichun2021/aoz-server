package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalWarJoinInternal {

    @MessageAction(action = RPCAction.superCarnivalWarJoinInternal, internal = true, comments = "跨服激战-参加战斗(跨服迁城操作)服务端消息")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war", comments = "跨服激战warId")
        public long warId;

        @MessageField(name = "x", comments = "目标服目标点x")
        public int x;

        @MessageField(name = "y", comments = "目标服目标点y")
        public int y;
    }

    @MessageAction(action = RPCAction.superCarnivalWarJoinInternal, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSuperCarnivalWarJoinInternal.Request innerReq;

        @MessageField(name = "abs", client = false)
        public List<ViewAllianceBattleTroop> allianceBattles;
    }

}
