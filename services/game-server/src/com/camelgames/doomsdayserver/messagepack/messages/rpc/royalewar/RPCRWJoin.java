package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWEnterData;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRWJoin {
    @MessageAction(action = RPCAction.rwJoin, comments = "GVG吃鸡加入战斗")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "soldier")
        public List<Integer> soldiers;

        @MessageField(name = "ed", client = false, comments = "加入战斗时的快照数据")
        public ViewRWEnterData enterData;

        @MessageField(name = "mojo", client = false, comments = "参加需要的黄金数")
        public int mojo;

    }

    @MessageAction(action = RPCAction.rwJoin)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCRWJoin.Request innerReq;

        @MessageField(name = "x", client = false)
        public Integer x;

        @MessageField(name = "y", client = false)
        public Integer y;

        @MessageField(name = "warId", client = false)
        public Long warId;

        @MessageField(name = "bf", client = false)
        public int battleField;

        @MessageField(name = "user_data")
        public ViewRWUpdateUserData userData;
    }
}
