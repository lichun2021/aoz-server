package com.camelgames.doomsdayserver.payment.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.messages.view.ViewVNPaymentConf;
import com.camelgames.rpc.RPCAction;

public class RPCVNGetPaymentItems {

    @MessageAction(action = RPCAction.vnGetPaymentItems)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.vnGetPaymentItems)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "fc") //成长基金相关充值
        public ViewVNPaymentConf fundConf;

        @MessageField(name = "fcc") //小月卡
        public List<ViewVNPaymentConf> fadeCardConf;

        @MessageField(name = "wc") //周卡
        public List<ViewVNPaymentConf> weekCard;

        @MessageField(name = "mcc") //月卡
        public ViewVNPaymentConf monthCardConf;

        @MessageField(name = "ppc") //礼包
        public List<ViewVNPaymentConf> packagePaymentConf;

        @MessageField(name = "mpc") //标准钻石充值
        public List<ViewVNPaymentConf> mojoPaymentConf;

        @MessageField(name = "epc") //wao比较特殊的礼包，aoz没有配
        public List<ViewVNPaymentConf> eventPackagePaymentConf;

        @MessageField(name = "sub") //wao的订阅，aoz没有配
        public List<ViewVNPaymentConf> subscriptionConf;
    }
}
