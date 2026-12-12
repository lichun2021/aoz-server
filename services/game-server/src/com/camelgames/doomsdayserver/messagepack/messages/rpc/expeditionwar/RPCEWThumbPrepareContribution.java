package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCEWThumbPrepareContribution {

    @MessageAction(action = RPCAction.ewThumbPrepareContribution)
    public static class Request extends RequestMessage {

        @MessageField(name = "t_uid")
        public Long thumbUserId;

    }

    @MessageAction(action = RPCAction.ewThumbPrepareContribution)
    public static class Response extends ResponseMessage {

        @MessageField(name="num")
        public Integer thumbNumbers;
    }
}
