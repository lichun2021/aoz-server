package com.camelgames.activityserver.configs;

import com.camelgames.tools.FileConfig;

public class Constants {

    public static String request_log_config_file_name = "log_config.conf";
    public static String proto_request_uri = "/api/";
    public static String http_request_uri_prefix = "/api2";
    public static String http_test_uri_prefix = "/api_test";
    public static String stream_test_uri_prefix = "/api2_test";

    public static final int cache_timeout = 3600;


    public static void init() {
    }
}
