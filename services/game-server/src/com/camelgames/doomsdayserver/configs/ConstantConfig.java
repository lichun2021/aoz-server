package com.camelgames.doomsdayserver.configs;

import com.camelgames.tools.FileConfig;
import com.camelgames.tools.MathUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConstantConfig {
    public static long default_admin_id = 1;
    public static int cache_timeout = 3600 * 24; // in seconds
    public static boolean is_allow_test_api = false;
    public static final int seconds_per_hour = 3600;
    public static final int max_warrior_in_battle = 200;
    public static int config_version = 0;
    public static int collection_time_scale = 3600;
    public static String battle_result_path = "battle_report";
    public static int refresh_random_node_interval = 10 * 60 * 1000;
    public static int clean_timeout_node_interval = 10 * 60 * 1000;

    public static String sso_server_url;
    public static String server_url;
    public static String payment_server_url;
    public static String onestore_payment_server_url;
    public static String activity_server_url;
    public static int server_id;
    public static boolean is_allow_gm_api = false;

    public static float base_percent_value = 1000.0f;
    public static float return_reward_off = 0.5F;
    public static int alliance_member_rank1 = 1; // 成员
    public static int alliance_member_rank2 = 2; // 精英
    public static int alliance_member_rank3 = 3; // 官员
    public static int alliance_member_rank4 = 4; // 副盟主
    public static int alliance_member_rank5 = 5; // 盟主
    public static boolean relocate_overlap = false;
    public static int troop_row_square_count = 4;
    public static int battle_retreat_time = 4;
    public static int battle_frame_time = 20;
    // 翻译 配置
    public static String google_trans_referrer = "www.google.com";
    public static String google_trans_key = "REDACTED_GOOGLE_API_KEY";
    public static String microsoft_trans_client_id = "617ff50e-91e3-459b-ada3-6125fb1186ec";
    public static String microsoft_trans_client_secret = "REDACTED_MS_TRANS_SECRET";
    public static int donate_cd = 15 * 60;// 秒
    public static int donate_max_cd = 4 * 60 * 60;// 秒
    public static int quick_fight_power_rate = 50;
    public static int quick_fight_min_power = 100000;
    public static int battle_report_expire_time = 14; // 战报过期时间,天
    public static int alliance_log_expire_time = 2; // 战报过期时间,天
    // 城外建筑初始参数
    public static List<Integer> outCityOpenSlots = Lists.newArrayList(12, 6, 6, 6, 6, 6);
    public static int outCityInitSlot = 100;

    public static int session_keepalive_time = 600;

    public static int in_allibattle_keepalive_time = 300;

    public static String descriptionUrl;
    public static String feedback_url;
    public static String forum_url;
    public static String review_pop_android;
    public static String review_pop_ios;
    public static boolean use_google_trans = false;
    public static float prepareBattleTime = 3f;
    public static String translation_feedback_url;
    public static int audit_status = 0;

    public static boolean isTest = false;
    /**
     * Map<Position , LandId>
     */
    public static Map<Integer, Integer> outCityPosLandMap = Maps.newConcurrentMap();

    public static int MaxChatMailNum = 100; // 聊天邮件最大数
    public static int MaxOtherMailNum = 300; // 其他类型邮件最大数

    public static int max_alliance_log_count = 200;
    public static boolean enable_trans = true;

    public static final int kingdom_member_king = 0;
    public static final int kingdom_member_good = 1;
    public static final int kingdom_member_bad = 2;
    public static String gg_trans_url = null;
    public static String gcm_api_key = "";

    public static String google_shorter_url = "www.googleapis.com/urlshortener/v1/url";
    public static String google_shorter_key = "REDACTED_GOOGLE_API_KEY";
    public static boolean is_baidu_short_url = false;
    public static String china_invite_url = "http://uri6.com/tkio/yme6Rja";

    public static String invite_server_url = "https://go.onelink.me/c4X3?pid=AOZ-invitation-in-Game";
    public static String verification_code_url = "http://124.172.234.157:8180/service.asmx/SendMessageStr";
    public static String verification_code_sig = "【旭日之城】您的验证码是：%s，请勿与他人分享";
    public static String verification_code_sig_majia = "【守望新纪元】您的验证码是：%s，请勿与他人分享";
    public static String verification_code_sig_majia2 = "【文明重启者】您的验证码是：%s，请勿与他人分享";
    public static String verification_code_sig_majia3 = "【旭日之城】您的验证码是：%s，请勿与他人分享";
    public static String verification_code_id = "300";
    public static String verification_code_name = "XRZC";
    public static String verification_code_pwd = "8888";

    public static int alliance_boss_territory = 500;

    @Deprecated
    public static boolean enable_captcha = false;
    public static boolean testSet35CityPos = false;
    public static final float replay_frame_time = 0.1f;
    public static final long frame_requency = (long) (replay_frame_time * 1000);

    public static boolean openCrossKingdomWarDebug = false;
    public static boolean openSpaceWarDebug = false;

    public static String fcmProxyAddr;
    public static int fcmProxyPort;
    public static boolean disableIOSActivationCode = false;
    
    public static int small_server = 0;
    public static String appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
    public static String appsflyerSyncMode = "auto";
    public static boolean taiqiCN = false;

    public static String kinesisCredentail = null;
    public static String kinesisStreamName = null;
    public static String kinesisStreamRegion = null;
    
    public static String AliyunAccessKeyId = "REDACTED_ALIYUN_ACCESS_KEY_ID";
    public static String AliyunAccessKeySecret = "REDACTED_ALIYUN_ACCESS_KEY_SECRET";
   
    public static int resourceLimit = 2000000000; //资源上限
    public static String camel_appgallery_public_key = "MIIBojANBgkqhkiG9w0BAQEFAAOCAY8AMIIBigKCAYEAhScjAGSkLvgQ2GfWLBTxLCrI65N+acyy0vgbSsDOLqley/if9+T5/zNVUULXOHL3Lo5Y4CRTE2hiAyp1Zc9ZuSjFOslMaAhP5D64IA7qJYijdVPpVsIGjShxYXo7HZU96xR74B/9/7CQ4/Q3u3/Eu9ZYzmWGyyHQ1UlOsPkUwrrZNxdqfFJOV9+sni4WaQ48Xjm0l7gLp5qfOTLeNk9BSIfxiD3vgMFwqBB4/hQoNmhg5W3o9dmGDlDiYwOt94hhZnmKXs5szet1kusZcztbX16YTZwJU86PTEAr00nA5X11+FLx3ARs3Bvrf9qUZ3Kvn1gV2uGkmq8jYW/VsWM2iKL1C18hO0+ql9G8btcPOxjxoCrv8mKdoD6ZUWnerxasMatBt162Ka55GUrBVbm1CFO7K7EqI+EkYf0S8yl/CsZU+ENw/Q9nCIQRiK/dA/9H2OKrZrPVVH9njifXWhaLmxnJaf39OplGtrxgkXDPfNt/6Mfn/iK/UhUTjrO9ZhY3AgMBAAE=";

    public static boolean useNewReflectLib = true;
    
    public static Map<String, List<String>> fbAppIdMap = Maps.newHashMap();

    public void init() {
        ConstantConfig.loadSystemConf();
    }

    public static void loadSystemConf() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();

        config_version = Integer.parseInt(config.getProperty("config_version"));

        String relocateOverlapStr = config.getProperty("relocate_overlap");
        if (!StringUtils.isEmpty(relocateOverlapStr)) {
            relocate_overlap = Boolean.parseBoolean(relocateOverlapStr);
        }

        google_trans_referrer = config.getProperty("google_trans_referrer");
        google_trans_key = config.getProperty("google_trans_key");

        microsoft_trans_client_id = config.getProperty("microsoft_trans_client_id");
        microsoft_trans_client_secret = config.getProperty("microsoft_trans_client_secret");

        outCityPosLandMap = new ConcurrentSkipListMap<Integer, Integer>();
        int initBlock = outCityInitSlot;
        for (int index = 0; index < outCityOpenSlots.size(); index++) {
            int max = initBlock + outCityOpenSlots.get(index);
            for (int pos = initBlock; pos < max; pos++) {
                outCityPosLandMap.put(pos, index);
            }

            initBlock = max;
        }
        sso_server_url = config.getProperty("sso_server_url");
        payment_server_url = config.getProperty("payment_server_url");
        onestore_payment_server_url = config.getProperty("onestore_payment_server_url");
        if (StringUtils.isEmpty(onestore_payment_server_url)) {
            onestore_payment_server_url = payment_server_url;
        }
        server_url = config.getProperty("server_url");
        server_id = Integer.parseInt(config.getProperty("server_id"));
        activity_server_url = config.getProperty("activity_server_url");
        descriptionUrl = config.getProperty("description_url");
        feedback_url = config.getProperty("feedback_url");
        forum_url = config.getProperty("forum_url");
        review_pop_android = config.getProperty("review_pop_android");
        review_pop_ios = config.getProperty("review_pop_ios");
        translation_feedback_url = config.getProperty("translation_feedback_url");
        String use_google_trans_str = config.getProperty("use_google_trans");
        if (!StringUtils.isEmpty(use_google_trans_str)) {
            use_google_trans = Boolean.parseBoolean(use_google_trans_str);
        }
        String is_allow_gm_api_str = config.getProperty("is_allow_gm_api");
        if (!StringUtils.isEmpty(is_allow_gm_api_str)) {
            is_allow_gm_api = Boolean.parseBoolean(is_allow_gm_api_str);
        }
        is_allow_test_api = is_allow_gm_api;

        String enable_trans_str = config.getProperty("enable_trans");
        if (!StringUtils.isEmpty(enable_trans_str)) {
            enable_trans = Boolean.parseBoolean(enable_trans_str);
        }
        gg_trans_url = config.getProperty("gg_trans_url");
        String gcm_api_key2 = config.getProperty("gcm_api_key");
        if (gcm_api_key2 != null) {
            String trimmedGcmKey = gcm_api_key2.trim();
            gcm_api_key = trimmedGcmKey.regionMatches(true, 0, "REDACTED_", 0, 9) ? "" : trimmedGcmKey;
        } else {
            gcm_api_key = "";
        }

        String str = config.getProperty("google_url_shorter");
        if (!StringUtils.isEmpty(str)) {
            google_shorter_url = str;
        }

        str = config.getProperty("google_shorter_key");
        if (!StringUtils.isEmpty(str)) {
            google_shorter_key = str;
        }

        str = config.getProperty("invite_server_url");
        if (!StringUtils.isEmpty(str)) {
            invite_server_url = str;
        }

        str = config.getProperty("alliance_boss_territory");
        if (!StringUtils.isEmpty(str)) {
            alliance_boss_territory = MathUtils.parseInt(str);
        }

        str = config.getProperty("audit_status");
        if (!StringUtils.isEmpty(str)) {
            audit_status = MathUtils.parseInt(str);
        }

        if (server_id == 0 || server_id == 9999) {
            audit_status = 1; //审核服默认都用审核状态
        }

        str = config.getProperty("is_baidu_short_url");
        if (StringUtils.isNotBlank(str)) {
            is_baidu_short_url = Boolean.parseBoolean(str);

        }
        str = config.getProperty("enable_captcha");
        if (StringUtils.isNotBlank(str)) {
            enable_captcha = Boolean.parseBoolean(str);
        }

        str = config.getProperty("test_set_35_city_pos");
        if (StringUtils.isNotBlank(str)) {
            testSet35CityPos = Boolean.parseBoolean(str);
        }

        str = config.getProperty("is_test");
        if (StringUtils.isNotBlank(str)) {
            isTest = Boolean.parseBoolean(str);
        }
        str = config.getProperty("openCrossKingdomWarDebug");
        if (StringUtils.isNotBlank(str)) {
            openCrossKingdomWarDebug = Boolean.parseBoolean(str);
        }
        str = config.getProperty("openSpaceWarDebug");
        if (StringUtils.isNotBlank(str)) {
            openSpaceWarDebug = Boolean.parseBoolean(str);
        }

        if (is_allow_test_api) {
            fcmProxyAddr = config.getProperty("fcm_proxy_addr");
            str = config.getProperty("fcm_proxy_port");
            if (StringUtils.isNotBlank(str)) {
                fcmProxyPort = Integer.parseInt(str);
            }
        }

        str = config.getProperty("disable_ios_activation_code");
        if (StringUtils.isNotBlank(str)) {
            disableIOSActivationCode = Boolean.parseBoolean(str);
        }
        
        str = config.getProperty("small_server");
        if (!StringUtils.isEmpty(str)) {
            small_server = MathUtils.parseInt(str);
        }
        
        str = config.getProperty("appsflyer_info_new_table");
        if (!StringUtils.isEmpty(str)) {
            appsflyerInfoNewTable = str;
        }

        str = config.getProperty("appsflyer_sync_enabled");
        if (!StringUtils.isEmpty(str)) {
            appsflyerSyncMode = str.trim();
        }

        kinesisCredentail = config.getProperty("kinesis_credential");
        kinesisStreamName = config.getProperty("kinesis_stream_name");
        kinesisStreamRegion = config.getProperty("kinesis_stream_region");
    
        str = config.getProperty("aliyun_access_key_id");
        if (!StringUtils.isEmpty(str)) {
        	AliyunAccessKeyId = str;
        }
        
        str = config.getProperty("aliyun_access_key_secret");
        if (!StringUtils.isEmpty(str)) {
        	AliyunAccessKeySecret = str;
        }

        str = config.getProperty("camel_appgallery_public_key");
        if (!StringUtils.isEmpty(str)) {
            camel_appgallery_public_key = str;
        }

        str = config.getProperty("new_reflect_lib");
        if (!StringUtils.isEmpty(str)) {
            useNewReflectLib = Boolean.parseBoolean(str);
        }
        
        fbAppIdMap.put("com.camelgames.aoz.vn.3T", Lists.newArrayList("626385785096420", "1680601592115048"));// camel_google_vn 转换fb应用 新appid -> 旧appid
    }

}
