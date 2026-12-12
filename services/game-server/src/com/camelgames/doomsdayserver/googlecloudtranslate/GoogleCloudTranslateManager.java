package com.camelgames.doomsdayserver.googlecloudtranslate;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.message.BasicHeader;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;

import java.util.HashMap;
import java.util.Map;

public class GoogleCloudTranslateManager {

    
    public static String doTranslate(long userId, String defText, GameLanguage tranLan) {
        String tranText = "";
        CloseableHttpResponse response = null;
        String reqMsg = processRequest(defText, tranLan);
        try {
            String url = ValveManager.instance.getGoogleTransUrl();
            if (Strings.isNullOrEmpty(url)) {
                throw new Exception("google trans url is null or empty! check activity.google_trans_url");
            }
            HttpPost post = new HttpPost(url);
            StringEntity s = new StringEntity(reqMsg, "utf-8");
            s.setContentEncoding(new BasicHeader(HTTP.CONTENT_TYPE, "application/json"));
            post.setEntity(s);
            post.setHeader("Accept-Language", "zh-CN");//en,zh-CN,zh-HK,zh-TW
            post.setHeader("Content-type", "application/json");
            post.setHeader("User-Agent", "Mozilla/4.0 (compatible; MSIE 5.0; Windows NT; DigExt)");
            post.setHeader("Accept", "application/json");
            CloseableHttpClient httpClient = HttpClientBuilder.create().build();
            response = httpClient.execute(post);
            if (response.getStatusLine().getStatusCode() == 200) {
                HttpEntity entity = response.getEntity();
                String body = EntityUtils.toString(entity, "utf-8");
                tranText = getText(body, userId, reqMsg);
            } else {
                LoggerService.error("user {} Google translate response error http code = {}, request msg {}",
                        userId, response.getStatusLine().getStatusCode(), reqMsg);
            }
        } catch (Exception e) {
            LoggerService.error("user {} Google translate error {}, request msg {}", userId, e.getMessage(), reqMsg);
        }
        return tranText;
    }
    
    @SuppressWarnings("unchecked")
    private static String processRequest(String defText, GameLanguage tranLan) {
        Map map = new HashMap<>();
        map.put("projectId", "aoz");
        map.put("text", defText);
        map.put("targetLanguage", tranLan.getMicrosoftCloudCode());
        return JsonUtils.toString(map);
    }
    
    @SuppressWarnings("rawtypes")
    private static String getText(String resp, long userId, String reqMsg) {
        String tranText = "";
        Map map = JsonUtils.fromStringToMap(resp);
        int code = ((Number) map.get("code")).intValue();
        if (code == 0) {
            Map dataMap = (Map) map.get("data");
            tranText = dataMap.get("text").toString();
        } else {
            LoggerService.debug("user {} Google translate error service code = {}, resp {}, request msg {}",
                    userId, code, resp, reqMsg);
        }
        return tranText;
    }
}
