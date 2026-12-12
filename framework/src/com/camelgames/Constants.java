package com.camelgames;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;

import java.util.List;

public class Constants {
    public static long default_redis_health_point = 10;
    public static int redis_timeout = 2500;
    public static int dblog_max_alert_counter = 30;
    public static long dblog_log_interval = 10;
    public static int dblog_alert_time = 1000;
    public final static String success = "success";
    public static final String api_servlet_prefix = "api";
    public static int default_memcached_timeout = 3600 * 12; // in seconds
    public static int default_memcached_conn_timeout = 10; // in seconds
    final public static int DEFAULT_MAX_TIMEOUTEXCEPTION_THRESHOLD = 98;

    public static String mysql_driver_class = "com.mysql.jdbc.Driver";
    public static int default_dist_mysql_max_pool_size = 10;
    public static int default_dist_mysql_min_pool_size = 0;
    public static int default_dist_mysql_init_pool_size = 0;
    public static String entry_object_dbnode_key = "edb";
    /* 服务配置信息 */
    public final static int error_unknown = 1;
    public final static int error_no_connection = 5;
    public final static int error_maintenance = 6;
    public static long MemcachedCheckInterval = 60000;
    public static long ChatClientCheckInterval = 60000;

    public final static String FORMAT = "format";
    public static final String UID_ATTR = "uid";

    // 不需要放入配置文件
    public static String request_log_config_file_name = "request_log_config.conf";
    // memcached key
    public static String mail_md5_key = "mail_md5_";

    public static String http_request_uri_prefix = "/api2";

    public static String http_request_uri_upload_usericon_prefix = "/api_upload";

    public static String http_test_uri_prefix = "/api_test";

    public static String stream_test_uri_prefix = "/api2_test";

    public final static String chat_server_token = "abcd1234";
    public static final int all_day_seconds = 86400;
    public static final long admin_id = 1;
    public static final int item_stack_num = 99999;

    public final static int payresult_status_unknown_error = 0;
    public final static int payresult_status_success = 1;
    public final static int payresult_status_duplicate = 2;
    public final static int payresult_status_sign_error = 3;


    public final static List<String> DMA_COUNTRY_CODES = Lists.newArrayList("AT", "BE", "BG", "CY", "CZ", "DK", "EE", "FI", "FR", "DE", "GR", "HR", "HU", "IE", "IT", "LV", "LT",
            "LU", "MT", "NL", "PL", "PT", "RO", "SK", "SI", "ES", "SE");
    public final static List<String> EFTA_COUNTRY_CODES = Lists.newArrayList("IS", "LI", "NO");

    public static boolean isDMA(String countryCode) {
        return DMA_COUNTRY_CODES.contains(countryCode);
    }

    public static boolean isEFTA(String countryCode) {
        return EFTA_COUNTRY_CODES.contains(countryCode);
    }

    public static boolean isEEA(String countryCode) {
        return isDMA(countryCode) || isEFTA(countryCode);
    }

    public static boolean isDMAForGoogle(String countryCode) {
        return !Strings.isNullOrEmpty(countryCode) && (isEEA(countryCode) || countryCode.equals("GB"));
    }
}
