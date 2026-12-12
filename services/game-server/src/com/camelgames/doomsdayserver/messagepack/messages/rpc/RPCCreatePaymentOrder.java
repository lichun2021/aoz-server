package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCreatePaymentOrder {

    @MessageAction(action = RPCAction.createPaymentOrder)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "p_t", comments = "1:wechat 其他:alipay")
        public Integer payType;

        @MessageField(name = "d_c", comments = "显示货币")
        public String displayCurrency;

        @MessageField(name = "c_t")
        public String currencyType;
        @MessageField(name = "c_a")
        public String currencyAmount;
    }

    @MessageAction(action = RPCAction.createPaymentOrder)
    public static class Response extends ResponseMessage {
        @MessageField(name = "g_order")
        public String gameOrderId;
        @MessageField(name = "ext")
        public String ext;

        @MessageField(name = "wpa_Id")
        public String wechatPartnerId;
        @MessageField(name = "wpr_Id")
        public String wechatPrepayId;
        @MessageField(name = "wn_Str")
        public String wechatNonceStr;
        @MessageField(name = "wt_stamp")
        public String wechatTimeStamp;
        @MessageField(name = "wsi")
        public String wechatSign;
        @MessageField(name = "game_uuid")
        public String gameUUID;
    }

}
