package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCLWJoin {

    @MessageAction(action = RPCAction.lwJoin, comments = "蛮荒加入战斗")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ed", client = false, comments = "加入战斗时的快照数据")
        public ViewLWEnterData enterData;
    }

    @MessageAction(action = RPCAction.lwJoin)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCLWJoin.Request innerReq;

        @MessageField(name = "x", client = false)
        public Integer x;

        @MessageField(name = "y", client = false)
        public Integer y;

        @MessageField(name = "warId", client = false)
        public Long warId;

        @MessageField(name = "user_data")
        public ViewLWUpdateUserData userData;
        
        @MessageField(name = "titan")
        public ViewTitan titan;
    }

}
