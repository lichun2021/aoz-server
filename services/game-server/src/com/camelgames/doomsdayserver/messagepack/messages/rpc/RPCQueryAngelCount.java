package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAngelCount {

    @MessageAction(action = RPCAction.queryAngelCount, comments = "查询玩家丧尸兵当前的总数")
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.queryAngelCount)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "c", comments = "玩家当前占用的丧尸兵数量，包括城内、出征部队、医院和活动")
        public int count;
    }

}
