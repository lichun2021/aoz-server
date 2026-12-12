package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNpcTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSWGetDefenceInfo {
    @MessageAction(action = RPCAction.swGetDefenceInfo, comments = "地格-查看侦察节点信息")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "跑马warId")
        public Long warId;
        @MessageField(name = "nid")
        public long nodeId;
    }

    @MessageAction(action = RPCAction.swGetDefenceInfo)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "t", comments = "玩家部队")
        public List<ViewTroop> troops = Lists.newArrayList();

        @MessageField(name = "nt", comments = "野怪")
        public List<ViewNpcTroop> npcTroops = Lists.newArrayList();

        @MessageField(name = "r_l")
        public Integer reinforcementLimit;
    }
}
