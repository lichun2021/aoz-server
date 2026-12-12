package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCSyncBattleChat {

    @MessageAction(action = RPCAction.syncBattleChat, internal = true)
    public static class Response extends CrossResponseMessage {

    }

}
