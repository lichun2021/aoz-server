package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCGetCBundleUrl {
    @MessageAction(action = RPCAction.ssoGetCBundleUrl)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "ch")
        public String channel;
        @MessageField(name = "v")
        public String version;
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "tq_token")
        public String taiqiToken;
        @MessageField(name = "idfa")
        public String idfa;
        @MessageField(name = "dev_id")
        public String deviceId;
        @MessageField(name = "uid")
        public String userId;
        @MessageField(name = "tt_t")
        public String douyinToken;
        @MessageField(name = "oaid")
        public String oaid;
        @MessageField(name = "tt_ext")
        public String douyinExtInfo;

    }

    @MessageAction(action = RPCAction.ssoGetCBundleUrl)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "bd_url_list")
        public List<String> bundleUrlList;
        @MessageField(name = "cc")
        public String countryCode;
        @MessageField(name = "is_enc", comments = "getServerList加密开关")
        public boolean isEnc;
        @MessageField(name = "dma")
        public Boolean isDMA;
        @MessageField(name = "i_dma_a")
        public Integer isDMAAgree;
        @MessageField(name = "adma")
        public Boolean advanceDMA;

        @MessageField(name = "open_log")
        public Boolean openLog;
    }


}
