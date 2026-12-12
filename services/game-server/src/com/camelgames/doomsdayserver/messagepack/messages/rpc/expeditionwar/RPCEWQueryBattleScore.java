package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;

public class RPCEWQueryBattleScore {

    @MessageAction(action = RPCAction.ewQueryBattleScore, comments = "新远征-查询战场快报")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQueryBattleScore)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s1")
        public List<ViewEWServerSimple> stage1;

        @MessageField(name = "s2")
        public List<ViewEWServerSimple> stage2;

        @MessageField(name = "s3")
        public List<ViewEWServerSimple> stage3;

    }

}
