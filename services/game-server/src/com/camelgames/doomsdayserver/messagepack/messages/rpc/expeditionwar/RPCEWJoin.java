package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;

public class RPCEWJoin {

    @MessageAction(action = RPCAction.ewJoin, comments = "新远征加入战斗")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ed", client = false, comments = "加入战斗时的快照数据")
        public ViewEWEnterData enterData;
    }

    @MessageAction(action = RPCAction.ewJoin)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCEWJoin.Request innerReq;

        @MessageField(name = "x", client = false)
        public Integer x;

        @MessageField(name = "y", client = false)
        public Integer y;

        @MessageField(name = "warId", client = false)
        public Long warId;

        @MessageField(name = "user_data")
        public ViewEWUpdateUserData userData;
        
        @MessageField(name = "titan")
        public ViewTitan titan;
    }

}
