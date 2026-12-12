package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmDeleteReportBan {

    @MessageAction(action = RPCAction.gmDeleteReportBan, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "report_id")
        public Integer reportId;
        @MessageField(name = "reportType")
        public Integer reportType;
    }

}
