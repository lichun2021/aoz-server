package com.camelgames.slg.gmtools;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.FileConfig;
import com.camelgames.tools.ServerUtility;

public class Constants {
    final static public int error_unknown_error = 1;
    final static public int error_access_deny = 2;
    final static public int error_need_login = 4;
    final static public int error_login_failed = 10;
    final static public int error_user_name_exist = 11;
    final static public int error_user_not_exist = 12;
    final static public int error_role_name_exist = 13;
    final static public int error_role_not_exist = 14;
    final static public int error_cannot_remove_role_with_existed_users = 15;
    final static public int error_resource_name_exist = 16;
    final static public int error_resource_not_exist = 17;
    final static public int error_server_group_intersection_one_server = 18;
    final static public int error_server_group_name_exist = 19;

    final static public int error_report_query_not_found = 50;
    final static public int error_report_query_miss_condition_value = 51;
    final static public int error_report_query_already_exists = 52;
    final static public int error_report_query_not_exists = 53;
    final static public int error_report_query_have_update = 54;

    final static public int error_gift_code_serise_not_exists = 60;
    final static public int error_gift_code_serise_already_exists = 61;
    static private List<Integer> showServerType = null;

    public static boolean getSystemConfigBooleanValue(String key) {
        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
        String value = config.getProperty(key);
        return StringUtils.equals(value, "true");
    }

    public static String getSystemConfigStringValue(String key) {
        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
        return config.getProperty(key);

    }

    private static Integer getSystemConfigIntValue(String key) {
        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
        String value = config.getProperty(key);
        if (value != null) {
            return Integer.parseInt(value);
        } else {
            return 0;
        }

    }

    public static boolean isMainManager() {
        return getSystemConfigBooleanValue("is_main_manager");

    } 
    public static boolean isChat() {
        return getSystemConfigBooleanValue("is_chat_repeat");

    }
    public static boolean businessAlarm() {
        return getSystemConfigBooleanValue("is_business_alarm");

    }
    public static String  getOverSeaRec() {
        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
        return config.getProperty("rec");
      
    }
    public static int getDefaultWorkingGroup() {
        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
        String value = config.getProperty("working_group_id");
        if (value != null) {
            return Integer.parseInt(value);
        } else {
            return 1;
        }

    }
    public static boolean isShowServer(int gameServerType) {
        if (showServerType == null) {
            String show_server_type = getSystemConfigStringValue("show_server_type");
            showServerType = ServerUtility.splitAsIntegerList(show_server_type, ",");
        }

        return showServerType.contains(gameServerType);
    }

    public static String getFileUploadPath() {
        String filePath = System.getProperty("user.dir");
        File uploadPath = new File(filePath + File.separator + "upload");
        if (!uploadPath.exists()) {
            uploadPath.mkdirs();
        }
        return uploadPath.getAbsolutePath();
    }

    public static String getFileDownloadPath() {
        String filePath = System.getProperty("user.dir");
        File downloadPath = new File(filePath + File.separator + "download");
        if (!downloadPath.exists()) {
            downloadPath.mkdirs();
        }
        return downloadPath.getAbsolutePath();
    }

    public static boolean isTest() {
        return getSystemConfigBooleanValue("is_test");
      
    }

    public static List<Integer> getAutoOpenServerType() {
        String serverTypes = getSystemConfigStringValue("auto_open_server");
        List<Integer> types = new ArrayList<Integer>();
        if (serverTypes != null) {
            for (String a : serverTypes.split(",")) {
                if (!StringUtils.isEmpty(a)) {
                    types.add(Integer.parseInt(a));
                }
            }

        }
        return types;
    }

    public static String getAlartApiAppId() {      
        return getSystemConfigStringValue("alert_api_app_id");

    }
    
    public static String getSSODBName() {      
        String value = getSystemConfigStringValue("sso_db_name");
        if(value==null){
        	value ="superking_sso";
        }
          return value;
    }

    public enum GameServerStatus {
        STATUS_MAINTAIN(-1), // STATUS_HOT(0),
        STATUS_NEW(1), STATUS_HIDDEN(2), STATUS_AUDIT(3), STATUS_FULL(4);
        private final int code;

        private GameServerStatus(int code) {
            this.code = code;
        }

        public int getCode() {
            return code;
        }

        public static GameServerStatus get(int code) {
            if (code == STATUS_MAINTAIN.getCode()) {
                return STATUS_MAINTAIN;
                // } else if (code == STATUS_HOT.getCode()) {
                // return STATUS_HOT;
            } else if (code == STATUS_NEW.getCode()) {
                return STATUS_NEW;
            } else if (code == STATUS_HIDDEN.getCode()) {
                return STATUS_HIDDEN;
            } else if (code == STATUS_AUDIT.getCode()) {
                return STATUS_AUDIT;
            } else if (code == STATUS_FULL.getCode()) {
                return STATUS_FULL;
            }
            return null;
        }
    }
    
    public static boolean isMaintain() {
        FileConfig config = (FileConfig) ApplicationBeanFactory.getBean("systemConfig");
        String isMainManager = config.getProperty("is_maintain");
        return StringUtils.equals(isMainManager, "true");
       
    }
}
