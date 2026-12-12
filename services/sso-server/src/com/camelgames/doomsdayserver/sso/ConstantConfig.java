package com.camelgames.doomsdayserver.sso;

import com.camelgames.tools.FileConfig;
import org.apache.commons.lang.StringUtils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ConstantConfig {
    public static int cache_timeout = 3600 * 24; // in seconds
    public static boolean is_allow_test_api = false;
    public static String uploadIconHttpUrl;
    public static String downloadIconHttpUrl;
    public static String taiqi_url_prefix;
    public static String taiqi_cpid;
    public static String taiqi_appid;
    public static String taiqi_sb_whitelist;
    public static int audit_zone_id = 2;
    public static Map<Integer,Locale> languages = new HashMap<Integer,Locale>();
    public static String vnIdcardSvrUrl;
    public static String fbRedirectUrl;

    public void init() {
        ConstantConfig.loadSystemConf();
    }

    public static void loadSystemConf() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();
        String allTestStr = config.getProperty("is_allow_test_api");
        if (allTestStr != null) {
            is_allow_test_api = Boolean.parseBoolean(allTestStr);
        }

        uploadIconHttpUrl = config.getProperty("upload_icon_http_url");
        if (StringUtils.isEmpty(uploadIconHttpUrl)) {
            throw new RuntimeException("uploadIconHttpUrl not set!");
        }
        downloadIconHttpUrl = config.getProperty("download_icon_http_url");
        if (StringUtils.isEmpty(downloadIconHttpUrl)) {
            throw new RuntimeException("downloadIconHttpUrl not set!");
        }

        taiqi_url_prefix = config.getProperty("taiqi_url_prefix");
        taiqi_cpid = config.getProperty("taiqi_cpid");
        taiqi_appid = config.getProperty("taiqi_appid");
        taiqi_sb_whitelist = config.getProperty("taiqi_sb_whitelist");
        if (taiqi_sb_whitelist == null) {
            taiqi_sb_whitelist = "";
        }
        vnIdcardSvrUrl = config.getProperty("vn_idcard_svr_url");
        fbRedirectUrl = config.getProperty("fb_redirect_url");
    }
    
    public static String getUserLanguage(int id) {
        Locale locale = languages.get(id);
        if(locale == null) {
           return Locale.US.toString();
        }
        return locale.toString();
    }
    static {
        languages.put(1, Locale.CHINA);
        languages.put(2, Locale.TAIWAN);
        languages.put(3, Locale.US);
        languages.put(4, Locale.TRADITIONAL_CHINESE);
        languages.put(5, Locale.JAPAN);
        languages.put(6, Locale.KOREA);
        languages.put(7, new Locale("ar"));
        languages.put(8, Locale.GERMAN);
        languages.put(9, new Locale("nl"));
        languages.put(10, Locale.FRENCH);
        languages.put(11, new Locale("es"));
        languages.put(12, new Locale("pt"));
        languages.put(13, new Locale("ru"));
        languages.put(14, new Locale("indo"));
        languages.put(15, new Locale("tai"));
        languages.put(16, new Locale("vn"));
        languages.put(17, Locale.ITALY);
        languages.put(18, new Locale("tr"));
        languages.put(19, new Locale("se"));
        languages.put(20, new Locale("heb"));
        languages.put(21, new Locale("my"));
        languages.put(22, new Locale("po"));
        languages.put(23, new Locale("fi"));
    }
}
