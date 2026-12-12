package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCQuitAlliBattle {
    @MessageAction(action = RPCAction.quitAlliBattle)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.quitAlliBattle)
    public static class Resposne extends AlliBattleResponseMessage {

    }
}
