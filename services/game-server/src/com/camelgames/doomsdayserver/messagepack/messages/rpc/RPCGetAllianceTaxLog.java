package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTaxLog;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAllianceTaxLog {

    @MessageAction(action = RPCAction.getAllianceTaxLog)
    public static class Request extends RequestMessage {
        @MessageField(name = "start")
        public Long startNum;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceTaxLog)
    public static class Response extends ResponseMessage {
        @MessageField(name = "taxes")
        public List<ViewTaxLog> taxes = Lists.newArrayList();
    }

}
