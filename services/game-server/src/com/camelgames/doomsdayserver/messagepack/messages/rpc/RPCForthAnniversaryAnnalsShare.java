package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCForthAnniversaryAnnalsShare {

    @MessageAction(action = RPCAction.forthAnniversaryReportShare)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.forthAnniversaryReportShare)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
        @MessageField(name = "s")
        public int state;
    }
}
