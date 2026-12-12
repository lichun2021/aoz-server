package com.camelgames.doomsdayserver.merge;

import java.io.UnsupportedEncodingException;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;

import com.camelgames.tools.FileConfig;
import com.camelgames.tools.JsonUtils;

public class ConstantConfig {
    public static int cache_timeout = 3600 * 24; // in seconds
    public static boolean is_allow_test_api = false;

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
    }
    
    public static void main(String[] args){
        try {
            Map map = JsonUtils.fromStringToMap("{\"result\": [{\"sso_server\": {\"data_db_password\": \"GW6XwG1Ne4km\",\"data_db_url\": \"jdbc:mysql://superkingssotest1-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superking_sso?useUnicode=true&characterEncoding=utf-8\",\"data_db_user\": \"root\",\"tag\": null,\"url\": \"54.244.110.238:9620\"},\"activity_server\": {\"data_db_password\": \"GW6XwG1Ne4km\",\"data_db_url\": \"jdbc:mysql://superkingssotest1-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/activity?useUnicode=true&characterEncoding=utf-8\",\"data_db_user\": \"root\",\"tag\": null,\"url\": \"54.244.110.238:9805\"},\"zones\": [{\"zone_id\": 1,\"name\": \"正式\"},{\"zone_id\": 2,\"name\": \"审核区\"},{\"zone_id\": 99,\"name\": \"备用区\"}],\"time_zone\": [],\"channels\": [{\"channel_name\": \"camel_amazon\",\"channel_display_name\": \"camel_amazon\"},{\"channel_name\": \"camel_cn2_ios\",\"channel_display_name\": \"camel_cn2_ios\"},{\"channel_name\": \"camel_cn_google\",\"channel_display_name\": \"camel_cn_google\"},{\"channel_name\": \"camel_cn_ios\",\"channel_display_name\": \"camel_cn_ios\"},{\"channel_name\": \"camel_cn_taptap\",\"channel_display_name\": \"camel_cn_taptap\"},{\"channel_name\": \"camel_google\",\"channel_display_name\": \"camel_google\"},{\"channel_name\": \"camel_ios\",\"channel_display_name\": \"camel_ios\"},{\"channel_name\": \"camel_jk_ios\",\"channel_display_name\": \"camel_jk_ios\"},{\"channel_name\": \"camel_taiqi\",\"channel_display_name\": \"camel_taiqi\"},{\"channel_name\": \"camel_zh_ios\",\"channel_display_name\": \"camel_zh_ios\"}],\"name\": \" 正式区\",\"game_servers\": [{\"log_db_password\": \"oJJVK9YricfY\",\"data_db_url\": \"jdbc:mysql://superking-g1test-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superkingdb1?useUnicode=true&characterEncoding=utf-8\",\"server_id\": 1,\"type\": 0,\"root_server_id\": 1,\"log_db_url\": \"jdbc:mysql://superkinglog.cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/s1?useUnicode=true&characterEncoding=utf-8\",\"url\": \"54.244.110.238:9720\",\"zone_id\": 1,\"data_db_password\": \"GW6XwG1Ne4km\",\"log_db_user\": \"root\",\"name\": \"server1\",\"data_db_user\": \"root\",\"tag\": null,\"time_zone_id\": 0},{\"log_db_password\": \"oJJVK9YricfY\",\"data_db_url\": \"jdbc:mysql://superking-g1test-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superkingdb2?useUnicode=true&characterEncoding=utf-8\",\"server_id\": 2,\"type\": 0,\"root_server_id\": 2,\"log_db_url\": \"jdbc:mysql://superkinglog.cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/s2?useUnicode=true&characterEncoding=utf-8\",\"url\": \"54.244.110.238:9720\",\"zone_id\": 1,\"data_db_password\": \"GW6XwG1Ne4km\",\"log_db_user\": \"root\",\"name\": \"server2\",\"data_db_user\": \"root\",\"tag\": null,\"time_zone_id\": 0}]}]}");
            String encodeStr = new String(Base64.encodeBase64(JsonUtils.toString(map).getBytes("utf-8")));
            System.out.println(encodeStr);
            System.out.println(new String(Base64.decodeBase64(encodeStr.getBytes())));
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
    }
}
