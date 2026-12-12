package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWEnterData;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWJoin {

    @MessageAction(action = RPCAction.swJoin, comments = "参加地格争夺活动")
    public static class Request extends CrossRequestMessage {
    	@MessageField(name = "soldier")
        public List<Integer> soldiers;
        @MessageField(name = "ed", client = false, comments = "加入战斗时的快照数据")
        public ViewSWEnterData enterData;
    }

    @MessageAction(action = RPCAction.swJoin)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSWJoin.Request innerReq;

        @MessageField(name = "warId", client = false)
        public Long warId;
        
        @MessageField(name = "sw_alli_nid",comments = "地格争夺联盟主殿位置")
        public Long survivalAlliNodeId;

        @MessageField(name = "user_data")
        public ViewSWUpdateUserData userData;
    }

}
