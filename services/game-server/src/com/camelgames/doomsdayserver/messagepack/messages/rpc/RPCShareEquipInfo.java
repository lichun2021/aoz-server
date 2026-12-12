package com.camelgames.doomsdayserver.messagepack.messages.rpc;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCShareEquipInfo {

    @MessageAction(action = RPCAction.shareEquipInfo)
    public static class Request extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;
        @MessageField(name = "g")
        public Integer gid;
        @MessageField(name = "l")
        public Integer level;
        @MessageField(name = "eg")
        public Integer excellentGid;
        @MessageField(name = "ev")
        public Integer excellentValue;
        @MessageField(name = "sl")
        public Integer strengthLvl;
    }

}
