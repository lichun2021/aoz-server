package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewVNPaymentConf;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCVNUpayGetPaymentItems
 * @ClassName: com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCVNUpayGetPaymentItems.java
 * @Description: 越南upay获取充值菜单
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-02-27
 */
public class RPCVNUpayGetPaymentItems {

    @MessageAction(action = RPCAction.vnUpayGetPaymentItems)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public long userId;
    }

    @MessageAction(action = RPCAction.vnUpayGetPaymentItems)
    public static class Response extends ResponseMessage {


        @MessageField(name = "mcg", comments = "越南固定金额换黄金物品Id")
        public int mojoChargeGid;

        @MessageField(name = "rate", comments = "越南盾兑换黄金比率")
        public int rate;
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
