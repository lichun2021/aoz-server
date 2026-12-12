package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCVnUpayCreatePaymentOrder
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVnUpayCreatePaymentOrder.java
 * @Description: 越南upay创建支付订单
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-02-27
 */
public class RPCVnUpayCreatePaymentOrder {

    @MessageAction(action = RPCAction.vnUpayCreatePaymentOrder)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "amount", comments = "越南支付金额对应的美元金额")
        public float amount;

        @MessageField(name = "upay_order_id", comments = "upay订单号")
        public String upayOrderId;
    }

    @MessageAction(action = RPCAction.vnUpayCreatePaymentOrder)
    public static class Response extends ResponseMessage {
        @MessageField(name = "g_order")
        public String gameOrderId;
        @MessageField(name = "ext")
        public String ext;
    }

}
