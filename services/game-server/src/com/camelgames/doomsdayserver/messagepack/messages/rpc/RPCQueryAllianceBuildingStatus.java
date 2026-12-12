package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAllianceBuildingStatus {

    @MessageAction(action = RPCAction.queryAllianceBuildingStatus)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.queryAllianceBuildingStatus)
    public static class Response extends ResponseMessage {
        @MessageField(name = "status")
        public Integer status; // 0:无 1:有 2:正在造 3:已回收
    }

}
