package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

@MessageAction
public class RPCTaiqiSelectServer {
    @MessageAction(action = RPCAction.ssoTaiqiSelectServer)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "md5")
        public String manifestMD5;
        @MessageField(name = "v")
        public String clientVersion;
        @MessageField(name = "ch")
        public String channel;
        @MessageField(name = "bd_t")
        public int bundleType;
        @MessageField(name = "dev_id")
        public String deviceId;

        @MessageField(name = "dev_m")
        public String deviceModel;
        @MessageField(name = "idfa")
        public String idfa;
        @MessageField(name = "tq_token")
        public String taiqiToken;
        @MessageField(name = "ipv6")
        public String ipv6;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "lz4")
        public Integer lz4;
    }

    @MessageAction(action = RPCAction.ssoTaiqiSelectServer)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "c_d_url")
        public String clientDownloadUrl;

        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "uid")
        public long id;
        @MessageField(name = "s_url")
        public String serverUrl;

        @MessageField(name = "s_url_6")
        public String serverUrlIPV6;

        @MessageField(name = "bd_url")
        public String bundleUrl;
        @MessageField(name = "s_h_url")
        public String serverHttpUrl;
        @MessageField(name = "mf_d")
        public String bundleManifestData;
        @MessageField(name = "mf_d_m")
        public String bundleManifestData_m;
        @MessageField(name = "ext0")
        public String extra0;
        @MessageField(name = "up_icon")
        public String uploadIconHttpUrl;
        @MessageField(name = "down_icon")
        public String downloadIconHttpUrl;;
        @MessageField(name = "tq_uid")
        public String taiqiUserId;;
        @MessageField(name = "pay_url")
        public String paymentUrl;
        @MessageField(name = "crn")
        public boolean createNew;

        @MessageField(name = "ck_bd")
        public Boolean checkBundleDownload;
        
        @MessageField(name = "autoGC")
        public Boolean gc;

        @MessageField(name = "bundle_size")
        public Integer bundleSize;
    }
}
