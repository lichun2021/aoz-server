package com.camelgames.doomsdayserver.payment.bean;

import com.camelgames.doomsdayserver.payment.service.LoggerService;
import com.google.api.client.googleapis.util.Utils;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.services.androidpublisher.AndroidPublisher;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GooglePayInfoConf {
    private String payChannel;
    private String jsonFile;
    private String packageName;
    private String security3vKey;
    private String gcmApiKey;
    private AndroidPublisher publisher;
    private static List<GooglePayInfoConf> infoList;
    public static void init() {
        getPayInfoList();
    }
    public static List<GooglePayInfoConf> getPayInfoList() {
        if (infoList == null) {
            File configFile = new File("conf/google_config.xml");
            List<GooglePayInfoConf> newList = new ArrayList<GooglePayInfoConf>();
            SAXReader reader = new SAXReader();
            Document document;
            try {
                document = reader.read(configFile);
                Element element = document.getRootElement();
                List<Element> list = (List<Element>) element.elements();
                for (Element item : list) {
                    GooglePayInfoConf googleInfo = new GooglePayInfoConf();
                    googleInfo.payChannel = item.element("channel").getTextTrim();
                    googleInfo.jsonFile = item.element("json_file").getTextTrim();
                    googleInfo.packageName = item.element("package_name").getTextTrim();
                    googleInfo.security3vKey = item.element("security3v_Key").getTextTrim();
                    googleInfo.gcmApiKey = item.element("gcm_api_key").getTextTrim();
                    newList.add(googleInfo);
                }
                infoList = newList;
                LoggerService.debug("load google config success file=" + configFile.getAbsolutePath());
            } catch (Exception e) {
                LoggerService.error("load google config error file=" + configFile.getAbsolutePath(), e);
            }
        }
        return infoList;

    }

    public static GooglePayInfoConf getPayInfo(String channel) {
        List<GooglePayInfoConf> list = getPayInfoList();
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
    
    public static void main(String[] args) {
        GooglePayInfoConf.getPayInfoList();
    }

    public AndroidPublisher getPublisher() throws Exception {
        if(this.publisher == null) {
            this.publisher = createPublisher();
        }
        return this.publisher;
    }

    private AndroidPublisher createPublisher() throws FileNotFoundException, IOException {
        GoogleCredentials credentials = GoogleCredentials.fromStream(new FileInputStream(this.getJsonFile())).createScoped(Lists.newArrayList("https://www.googleapis.com/auth/androidpublisher"));
        HttpRequestInitializer requestInitializer = new HttpCredentialsAdapter(credentials);
        AndroidPublisher publisher = new AndroidPublisher.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory(), requestInitializer).setApplicationName(this.getPackageName()).build();
        return publisher;
    }

    public static GooglePayInfoConf getPayInfoByPackageName(String packageName) {
        List<GooglePayInfoConf> list = getPayInfoList();
        if (list == null || list.isEmpty()) {
            return null;
        }
        for (GooglePayInfoConf info : list) {
            if (StringUtils.equals(info.packageName, packageName)) {
                return info;
            }
        }
        return null;
    }
}
