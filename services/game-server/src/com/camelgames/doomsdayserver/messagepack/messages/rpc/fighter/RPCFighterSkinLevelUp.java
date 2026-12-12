package com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFighterSkinLevelUp {

    @MessageAction(action = RPCAction.fighterSkinLevelUp)
    public static class Request extends RequestMessage {

        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "s_gid")
        public Integer skinGid;
    }
}
