package com.camelgames.messages.internalrpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewSuccessRecordFlameRefund;
import com.camelgames.rpc.RPCAction;

public class RPCSuccessRecordFlameRefund {
    @MessageAction(action = RPCAction.successRecordFlameRefund)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "refund_order")
        public ViewSuccessRecordFlameRefund refundOrder;

        @MessageField(name = "real_orders")
        public List<ViewSuccessRecordFlameRefund> realOrders = new ArrayList<ViewSuccessRecordFlameRefund>();

    }

    @MessageAction(action = RPCAction.successRecordFlameRefund)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public int status;// 0失败，1成功，2已支付重复订单
    }
}
