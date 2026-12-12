package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQuerySpecialWarSoliderCount {

    @MessageAction(action = RPCAction.querySpecialWarSoliderCount, comments = "查询进入第三方战场,巅峰,秘境,蛮荒,跑马,新远征士兵数量")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.querySpecialWarSoliderCount)
    public static class Response extends ResponseMessage {

        @MessageField(name = "sc", comments = "普通士兵数量")
        public int soldiersCount;

        @MessageField(name = "tc", comments = "总数")
        public int totalCount;

    }

}
