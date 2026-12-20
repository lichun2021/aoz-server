package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

public class GooglePayInfoConf {
    private String payChannel;
    private String jsonFile;
    private String packageName;
    private String security3vKey;
    private String gcmApiKey;
    private String fcmProjectId;
    private String fcmJson;
    private static List<GooglePayInfoConf> infoList;

    static public void addnewConf(Row row) {
        if(infoList == null) {
            infoList = new ArrayList<GooglePayInfoConf>();
        }
        GooglePayInfoConf in = new GooglePayInfoConf();
        in.payChannel = row.getCellByName("channel").getString();
        in.jsonFile = row.getCellByName("json_file").getString();
        in.packageName = row.getCellByName("package_name").getString();
        in.security3vKey= row.getCellByName("security3v_Key").getString();
        in.gcmApiKey = row.getCellByName("gcm_api_key").getString();
        in.fcmProjectId = row.getCellByName("fcm_project_id").getString();
        in.fcmJson = row.getCellByName("fcm_json").getString();
        infoList.add(in);
    }
    

    public static List<GooglePayInfoConf> getInfoList() {
        return infoList;
    }


    public static GooglePayInfoConf getPayInfo(String channel) {
        List<GooglePayInfoConf> list = getInfoList();
        if (list == null || list.isEmpty()) {
            return null;
        }
        GooglePayInfoConf baseInfo = null;
        for (GooglePayInfoConf info : list) {
            if (StringUtils.equals(info.payChannel, channel)) {
                return info;
            }
            if (StringUtils.equals(info.payChannel, "camel_google")) {
                baseInfo = info;
            }
        }
        return baseInfo;
    }
    public String getPayChannel() {
        return payChannel;
    }
    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }
    public String getJsonFile() {
        return jsonFile;
    }
    public void setJsonFile(String jsonFile) {
        this.jsonFile = jsonFile;
    }
    public String getPackageName() {
        return packageName;
    }
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    public String getSecurity3vKey() {
        return security3vKey;
    }
    public void setSecurity3vKey(String security3vKey) {
        this.security3vKey = security3vKey;
    }
    public String getGcmApiKey() {
        return gcmApiKey;
    }
    public void setGcmApiKey(String gcmApiKey) {
        this.gcmApiKey = gcmApiKey;
    }
    public String getFcmProjectId() {
        return fcmProjectId;
    }
    public String getFcmJson() {
        return fcmJson;
    }
}
