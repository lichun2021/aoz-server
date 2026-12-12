package com.camelgames.doomsdayserver.merge.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMToolMerge {
    @MessageAction(action = RPCAction.gmStartMerge, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "get_log")
        public Boolean isGetLog = false;

        @MessageField(name = "detail")
        public boolean detail = false;

        @MessageField(name = "is_check")
        public Boolean check = false;

        @MessageField(name = "source_id")
        public String sourceId;

        @MessageField(name = "target_id")
        public int targetId;


        @MessageField(name = "target_server_url")
        public String targetServerUrl;
        @MessageField(name = "target_db_url")
        public String targetDBUrl;
        @MessageField(name = "target_db_user")
        public String targetDBUser;
        @MessageField(name = "target_db_password")
        public String targetDBPassword;
    }

    @MessageAction(action = RPCAction.gmStartMerge, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "status")
        public String status;
    }

}
