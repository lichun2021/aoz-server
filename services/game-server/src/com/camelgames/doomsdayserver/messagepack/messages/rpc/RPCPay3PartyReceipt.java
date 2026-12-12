package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCPay3PartyReceipt {
    @MessageAction(action = RPCAction.pay3PartyReceipt)
    public static class Request extends RequestMessage {
        @MessageField(name = "source")
        public String source;
        @MessageField(name = "recps")
        public String receipt;
        @MessageField(name = "g_order")
        public String gameOrderId;
        @MessageField(name = "ios_trans_id")
        public String iosTransactionId;
    }

    @MessageAction(action = RPCAction.pay3PartyReceipt)
    public static class Response extends ResponseMessage {
        @MessageField(name = "st")
        public int status = 0;
        @MessageField(name = "f_p")
        public boolean firstPay;

        @MessageField(name = "p_t")
        public PaymentType payType;

        @MessageField(name = "m")
        public int mojo;

        @MessageField(name = "r")
        public List<Integer> rewards;

        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "pid")
        public String productId;

        @MessageField(name = "p")
        public float price;
        
        @MessageField(name = "g_order")
        public String gameOrderId;

        @MessageField(name = "recps")
        public String receipt; //韩国onestore需要的数据，直接把输入的receipt返回

        @MessageField(name = "nr")
        public List<Reward> newRewards;
        
        @MessageField(name = "sandbox", comments = "true:沙盒, nil, false:正常充值")
        public Boolean sandBox;
        
        @MessageField(name = "aoz_coin")
        public int aozCoin;

        @MessageField(name = "a_c", comments = "支付服务器已经消费订单，客户端不再重复消费")
        public Boolean alreadyConsume;
    }

}
