package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWBattleScore;

public class RPCLWQueryBattleScore {

    @MessageAction(action = RPCAction.lwQueryBattleScore, comments = "蛮荒-查询战场快报")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.lwQueryBattleScore)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s1")
        public ViewLWBattleScore stage1;

        @MessageField(name = "s2")
        public ViewLWBattleScore stage2;

        @MessageField(name = "s3")
        public ViewLWBattleScore stage3;

        @MessageField(name = "s4")
        public ViewLWBattleScore stage4;

    }

}
