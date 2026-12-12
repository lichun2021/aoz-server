package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

//似乎是老的消息，已经废弃了
@Deprecated
public class RPCSuperCarnivalWarSyncStatus {

    @MessageAction(action = RPCAction.superCarnivalWarSyncStatus, internal = true, comments = "跨服激战-同步状态")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "warId")
        public Long warId;

    }

}
