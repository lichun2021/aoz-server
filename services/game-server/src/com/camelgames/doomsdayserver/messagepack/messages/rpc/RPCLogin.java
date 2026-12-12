package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCLogin {
    @MessageAction(action = RPCAction.login)
    public static class Request extends RequestMessage {
        @MessageField(name = "au_k")
        public String authKey;
        /**
         * 玩家所有的邮件id列表
         */
        @MessageField(name = "mails")
        public List<Long> mailIds;
        @MessageField(name = "appn", comments = "登陆时包名")
        public String appName;
        @MessageField(name = "lang")
        public Integer language;
        @MessageField(name = "ch")
        public String channel;
        @MessageField(name = "cou_c")
        public String countryCode;
        @MessageField(name = "dev_id")
        public String deviceId;
        @MessageField(name = "dev_model")
        public String deviceModel;
        @MessageField(name = "client_v")
        public String clientVersion;
        @MessageField(name = "os")
        public String os_version;
        @MessageField(name = "mid")
        public Long maxMailId;
        @MessageField(name = "czt")
        public Integer clientZeroTime;

        @MessageField(name = "clit")
        public Integer clientTouch; // 客户端触摸震动标记
        @MessageField(name = "clip")
        public Integer clientPower;// 客户端电量*1000标记
        @MessageField(name = "cm", comments = "客户端内存")
        public Long clientMemory;
        @MessageField(name="icop", comments = "客户端是否开启了推送：true-开启，false-没有开启")
        public Boolean isClientOpenPush;

        @MessageField(name="s_url", comments = "记录客户端Login实际连接的游戏服地址, 注意由于客户端实现原因，这个字段的值不一定准确(例如有3个备选url,这个值可能是列表中的第一个,而不是实际的url)")
        public String serverUrl;

    }

    @MessageAction(action = RPCAction.login)
    public static class Response extends ResponseMessage {
        /**
         * 玩家最新的邮件ID
         */
        @MessageField(name = "token")
        public String token;
        @MessageField(name = "desc_url")
        public String descriptionUrl; // 游戏
        @MessageField(name = "feed_url")
        public String feedbackUrl; // 反馈
        @MessageField(name = "forum_url")
        public String forumUrl; // 论坛
        @MessageField(name = "fb_ref_url")
        public String facebookReferUrl;
        @MessageField(name = "gg_trans_url")
        public String googleTransUrl;
        @MessageField(name = "baidu_trans_url")
        public String baiduTransUrl;
        @MessageField(name = "gg_cn_trans_url")
        public String googleCNTransUrl;
        @MessageField(name = "rp_android")
        public String reviewPopAndroid;
        @MessageField(name = "rp_ios")
        public String reviewPopIOS;
        @MessageField(name = "trans_fb_url")
        public String translationFeedbackUrl;
        @MessageField(name = "ban_time")
        public Integer banTime;
        @MessageField(name = "create_time")
        public Integer create_time;
        @MessageField(name = "ban_user")
        public Integer banUser;
        @MessageField(name = "audit_status")
        public int auditStatus;
        @MessageField(name = "term_url")
        public String userTermUrl; // 用户弹板URl

        @MessageField(name = "cg")
        public boolean openingCG; // 用户弹板URl

        @MessageField(name = "a_c")
        public Boolean activationCode;
        
        @MessageField(name = "r_p_u")
        public String reviewPopUrl;

        @MessageField(name = "ck_em") //是否做加强模拟器检查
        public Boolean checkEmulator;

        @MessageField(name = "j_p", comments = "是否默认跳过序章")
        public Boolean jumpPrologue;

        @MessageField(name="blks",comments = "是否开启黑屏UI")
        public Boolean openBlackUi;

        @MessageField(name="bm_mem",comments = "是否开启大地图内存池")
        public Boolean openLargeMapMemoryPool;

        @MessageField(name = "day1", comments = "是否是玩家次留登录(注册以后第2天登录)")
        public Boolean retentionDay1;

        @MessageField(name = "day7", comments = "是否是玩家7留登录(注册以后第8天登录)")
        public Boolean retentionDay7;

        @MessageField(name="brg", comments = "是否启用战斗录像非场景化")
        public Boolean battleReplayGo;

        @MessageField(name="lg_cg", comments = "是否播放登录CG")
        public Boolean loginCG;

        @MessageField(name = "cnp", comments = "是否为cn服用户,不传表示非cn服")
        public Boolean cnPlayer;

        @MessageField(name = "cn_sid", comments = "cn服serverId")
        public Integer cnServerId;

        @Deprecated
        @MessageField(name = "minimap", comments = "是否使用最新的minimap实现,已经变成默认实现，后续可以删除不传了")
        public Boolean miniMap;

        @MessageField(name = "pow_as", comments = "是否启用战力评估")
        public Boolean powerAssess;

        @Deprecated
        @MessageField(name = "simpleMode", comments = "是否开启pvp精简模式,已经变成默认实现，后续可以删除不传了")
        public Boolean pvpSimpleMode;

        @MessageField(name = "as_m_l", comments = "是否开启异步处理行军线")
        public Boolean asyncMarchingLine;

        @MessageField(name = "as_m_s", comments = "是否开启异步处理行军士兵")
        public Boolean asyncMarchingSoldier;

        @MessageField(name = "new_hero_rc", comments = "新副官上线时间")
        public Long newHeroRecruitTime;

        @MessageField(name = "t_index", comments = "玩家使用的引导编号, 如果不传默认为0")
        public Integer tutorialIndex;

        @MessageField(name = "vn_au_n", comments = "越南包登录用户名")
        public String vnAuthName;
        @MessageField(name = "vn_v", comments = "越南包登录用户实名认证状态")
        public Boolean vnVerify;

        @MessageField(name = "dic", comments = "0:正常状态  1:等待注销 2:已注销")
        public Integer destroyIosState;

        @MessageField(name = "dit", comments = "dic=1,2时表示注销时间,dic=0时nil")
        public Integer destroyIosTime;
        
        @MessageField(name = "pbct", comments = "")
        public List<String> platformBindChannelTypes = Lists.newArrayList();

        @MessageField(name = "ar_u", comments = "返回true的时候阿语包用户资源方向也按从左到右显示")
        public Boolean arabResUser;

        @MessageField(name = "n_t", comments = "normal user token")
        public String normalUserToken;
        @MessageField(name = "r_n_t")
        public Integer refreshNormalUserTokenInterval;
        @MessageField(name = "dma")
        public Boolean isDMA;
        @MessageField(name = "b_gdpr")
        public boolean isAgreeGdpr;
    }
}
