package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWAddWallHp {

    @MessageAction(action = RPCAction.ewAddWallHp, comments = "新远征-城墙血量回复")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "新远征warId")
        public Long warId;
        @MessageField(name = "um", comments = "true:用钻 false:用道具")
        public boolean useMojo;
        @MessageField(name = "g", comments = "道具gid")
        public int gid;
        @MessageField(name = "l", comments = "道具lvl")
        public int level;
        @MessageField(name = "c", comments = "道具cnt")
        public int count;
    }

    @MessageAction(action = RPCAction.ewAddWallHp)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "innr", client = false)
        public RPCEWAddWallHp.Request innerReq;
    }

}
