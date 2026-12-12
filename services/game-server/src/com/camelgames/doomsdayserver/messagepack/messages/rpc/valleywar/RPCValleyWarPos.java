package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCValleyWarPos {

    @MessageAction(action = RPCAction.valleyWarPos, comments = "联盟频道请求支援")
    public static class Request extends RequestMessage {
        @MessageField(name = "desc", comments = "描述")
        public String desc;
        @MessageField(name = "n_i", comments = "gid")
        public Integer nodeId;
        @MessageField(name = "s", comments = "服务器ID")
        public Integer serverId;
        @MessageField(name = "aid", client = false, comments = "联盟ID")
        public Long allianceId;
    }



}
