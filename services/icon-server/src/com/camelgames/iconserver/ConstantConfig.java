package com.camelgames.iconserver;

import java.io.File;

import org.apache.commons.lang.StringUtils;

import com.camelgames.tools.FileConfig;

public class ConstantConfig {
    public static int cache_timeout = 3600 * 24; // in seconds
    public static boolean is_allow_test_api = false;
    public static String default_version = "1.0";
    public static boolean debug = false;
    public static String sso_server_url;
    public static String temp_repository;
    public static String bucket_name;
    public static String downloadIconHttpUrl;
    public static String aliyun_oss_endpoint = "oss-cn-hangzhou.aliyuncs.com";
    public static String aliyun_oss_access_key_id = "REDACTED_ALIYUN_ACCESS_KEY_ID";
    public static String aliyun_oss_access_key_secret = "REDACTED_ALIYUN_ACCESS_KEY_SECRET";
    
    public static String aliyun_bucket_sub_path = "";
    public void init() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();

        String debugStr = config.getProperty("battle_engine_server");
        if (!StringUtils.isEmpty(debugStr)) {
            debug = Boolean.parseBoolean(debugStr);
        }
        sso_server_url = config.getProperty("sso_server_url");
        temp_repository = config.getProperty("temp_repository");
        bucket_name = config.getProperty("bucket_name");
        downloadIconHttpUrl = config.getProperty("download_icon_http_url");
        aliyun_oss_endpoint = config.getProperty("download_icon_http_url");
        aliyun_oss_access_key_id = config.getProperty("aliyun_oss_access_key_id");
        aliyun_oss_access_key_secret = config.getProperty("aliyun_oss_access_key_secret");
        aliyun_bucket_sub_path = config.getProperty("aliyun_bucket_sub_path");
        if(aliyun_bucket_sub_path == null) {
        	aliyun_bucket_sub_path = "";
        }
        File file = new File(temp_repository);
        if (!file.exists())
            file.mkdir();
    }

}
