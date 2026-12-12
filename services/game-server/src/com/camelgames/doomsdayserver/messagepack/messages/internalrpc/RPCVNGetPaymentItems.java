package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewVNPaymentConf;
import com.camelgames.rpc.RPCAction;

public class RPCVNGetPaymentItems {

    @MessageAction(action = RPCAction.vnGetPaymentItems)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.vnGetPaymentItems)
    public static class Response extends ResponseMessage {
        @MessageField(name = "fc")
        public ViewVNPaymentConf fundConf;
        @MessageField(name = "fcc")
        public List<ViewVNPaymentConf> fadeCardConf;
        @MessageField(name = "wc")
        public List<ViewVNPaymentConf> weekCard;
        @MessageField(name = "mcc")
        public ViewVNPaymentConf monthCardConf;
        @MessageField(name = "ppc")
        public List<ViewVNPaymentConf> packagePaymentConf;
        @MessageField(name = "mpc")
        public List<ViewVNPaymentConf> mojoPaymentConf;
        @MessageField(name = "epc")
        public List<ViewVNPaymentConf> eventPackagePaymentConf;
        @MessageField(name = "sub")
        public List<ViewVNPaymentConf> subscriptionConf;
    }
}


