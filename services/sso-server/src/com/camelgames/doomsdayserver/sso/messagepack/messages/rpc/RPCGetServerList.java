package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

import java.util.List;

@MessageAction
public class RPCGetServerList {
    @MessageAction(action = RPCAction.ssoGetServerList)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "au_k")
        public String authKey;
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
        @MessageField(name = "rl_in")
        public String gamePoint;
        @MessageField(name = "ipv6")
        public String ipv6;

        @MessageField(name = "lz4")
        public Integer lz4;

        @MessageField(name = "nomfd")
        public Integer nomfd;
        @MessageField(name = "is_enc")
        public boolean isEnc;
        @MessageField(name = "enc")
        public String enc;
        @MessageField(name = "tt_t")
        public String douyinToken;
        @MessageField(name = "oaid")
        public String oaid;
        @MessageField(name = "tt_ext")
        public String douyinExtInfo;

    }

    @MessageAction(action = RPCAction.ssoGetServerList)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "uid")
        public long id;
        @MessageField(name = "s_url")
        public String serverUrl;

        @MessageField(name = "s_url_6")
        public String serverUrlIPV6;

        @MessageField(name = "s_url_list", comments = "返回的游戏服地址，可以支持多个，一定会包含一个支持ipv6的地址，可以用来代替 s_url/s_url_6 两个字段")
        public List<String> serverUrlList;


        @MessageField(name = "bd_url")
        public String bundleUrl;

        @MessageField(name = "bd_url_list", comments = "和原来的bundleUrl对应，多个下载bundle的链接列表")
        public List<String> bundleUrlList;

        @MessageField(name = "s_h_url")
        public String serverHttpUrl;
        @MessageField(name = "c_d_url")
        public String clientDownloadUrl;
        @MessageField(name = "mf_d")
        public String bundleManifestData;

        @MessageField(name = "mf_d_md5")
        public String bundleManifestDataMd5;

        @MessageField(name = "mf_d_m")
        public String bundleManifestData_m;
        @MessageField(name = "ext0")
        public String extra0;
        @MessageField(name = "up_icon")
        public String uploadIconHttpUrl;
        @MessageField(name = "down_icon")
        public String downloadIconHttpUrl;;

        @MessageField(name = "down_sound", comments = "下载音频文件的链接")
        public String downloadSoundHttpUrl;

        @MessageField(name = "down_video")
        public String downloadVideoHttpUrl;

        @MessageField(name = "down_sound_list", comments = "和原来的down_sound对应, 多个下载音频文件的链接列表")
        public List<String> downloadSoundHttpUrlList;
        @MessageField(name = "down_video_list")
        public List<String> downloadVideoHttpUrlList;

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

        @MessageField(name = "n_v_res")
        public Boolean userNewVerRes;

        @MessageField(name = "open_log")
        public Boolean openLog;

        @MessageField(name = "skad", comments = "控制客户端是否执行skadnetwork自定义归因,默认为负值")
        public Boolean skad;

        @MessageField(name = "att", comments = "控制客户端是否弹出att弹窗")
        public Boolean att;

        @MessageField(name = "isServerMerge", comments = "true:服务器处于合服状态  false:正常状态")
        public boolean isServerMerge = false;
        
        @MessageField(name = "vn_idc_url", comments = "越南包体实名认证服务器地址")
        public String VNIdcardSvrUrl;

        @MessageField(name = "nosmobe", comments = "必要资源加载失败时弹窗")
        public Boolean nosmobe;

        @MessageField(name = "clklt")
        public Boolean cleanLuaTable;
        @MessageField(name = "enc", comments = "加密结果")
        public String enc;
    }
}
