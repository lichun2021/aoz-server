package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTransferServer {
    @MessageAction(action = RPCAction.transferServer)
    public static class Request extends RequestMessage {
        @MessageField(name = "data_str")
        public String dataStr;
        @MessageField(name = "f_server_id")
        public int fromServerId;
        @MessageField(name = "source_server_id", comments = "跳服玩家原始服务器")
        public int sourceServerId;

        @MessageField(name = "source_user_id", comments = "跳服玩家userId")
        public long sourceUserId;

    }
}
