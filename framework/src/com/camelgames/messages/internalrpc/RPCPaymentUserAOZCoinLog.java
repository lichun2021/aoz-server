package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserAOZCoinLog;
import com.camelgames.messages.view.ViewUserJailBreakLog;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCPaymentUserAOZCoinLog {
    @MessageAction(action = RPCAction.paymentUserAOZCoinLog)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "list")
        public List<ViewUserAOZCoinLog> list;

        @MessageField(name = "jail_break_list")
        public List<ViewUserJailBreakLog> jailBreakList;

    }

    @MessageAction(action = RPCAction.paymentUserAOZCoinLog)
    public static class Response extends BaseResponseMessage {

        @MessageField(name = "status")
        public Integer status;

    }
}
