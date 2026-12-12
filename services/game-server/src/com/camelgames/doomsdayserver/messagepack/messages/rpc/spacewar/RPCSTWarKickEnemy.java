package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarKickEnemy {

    @MessageAction(action = RPCAction.STWarKickEnemy, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war_id")
        public Long warId;
        @MessageField(name = "kick_user_ids")
        public List<Long> kickUserIds = Lists.newArrayList();
    }

}
