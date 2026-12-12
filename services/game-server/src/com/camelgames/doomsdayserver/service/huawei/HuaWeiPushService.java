package com.camelgames.doomsdayserver.service.huawei;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.JsonUtil;
import com.google.common.collect.Maps;

public class HuaWeiPushService {

    public static com.camelgames.doomsdayserver.service.huawei.HuaWeiPushService instance =
            new com.camelgames.doomsdayserver.service.huawei.HuaWeiPushService();

    /**
     * https://developer.huawei.com/consumer/cn/doc/30101
     * 
     * 2.1 获取APP ID
     * 
     * 创建并管理应用，获取产品的APP ID（下文中提及的client_id值传此处APP ID值）和APP
     * SECRET（下文中提及的client_secret值传此处APP SECRET值）。
     */
    private static final String APP_ID = "103102923";
    private static final String CLIENT_SECRET = "5e67ef6e062e759848d28a126a7c2a3c048206d7450bd3b16d893592249f2250";

    public static void main(String[] args) {
        long userId = 0;
        String token = "AOi9bBEQ25M20NUKUbWRSVE1mHHbuFpR2uZHEZQqgMBT2VIgRKBOimJM4Y1Jt3VH_4Wrs-45HRH1TAtOTI0d89xG-4oPgedvktV_uMn8oW-6jiAT6oOVKR2X-VuoyLHTAQ";
        String title = "巨霸小泥怪你大爷";
        String content = "巨霸大泥怪你小爷";
        com.camelgames.doomsdayserver.service.huawei.HuaWeiPushService.instance.pushToHuaWeiServer(userId, token, title, content);
    }

    public void pushToHuaWeiServer(long userId, String clientToken, String title, String content) {
        String tokenStr = "";
        String pushStr = "";
        try {
            // 第一步:得到access_token
            Map<String, String> tokenParamMap = Maps.newHashMap();
            tokenParamMap.put("grant_type", "client_credentials");
            tokenParamMap.put("client_id", APP_ID);
            tokenParamMap.put("client_secret", CLIENT_SECRET);

            String str = postMap("https://oauth-login.cloud.huawei.com/oauth2/v3/token", tokenParamMap);
            Map<String, String> respMap = JsonUtil.jsonStrToMap(str);
            tokenStr = respMap.containsKey("access_token") ? respMap.get("access_token") : "";

            // 第二步:发推送
            JSONObject message = new JSONObject();

            JSONObject android = new JSONObject();
            JSONObject notification = new JSONObject();
            notification.put("title", title);
            notification.put("body", content);
            JSONObject notificationType = new JSONObject();
            notificationType.put("type", 3);
            notification.put("click_action", notificationType);
            android.put("notification", notification);
            message.put("android", android);

            JSONArray ja = new JSONArray();
            ja.put(clientToken);
            message.put("token", ja);

            JSONObject jData = new JSONObject();
            jData.put("validate_only", false);
            jData.put("message", message);

            pushStr = postJSON("https://push-api.cloud.huawei.com/v1/" + APP_ID + "/messages:send", tokenStr, jData.toString());
        } catch (Throwable e) {

        }
        LoggerService.debug("push huawei user_id:{} client_token:{} token_resp:{} push_resp:{} title:{} content:{}", userId, clientToken, tokenStr, pushStr, title, content);
    }

    // 采用HttpClient进行post
    private static String postMap(String api_url, Map<String, String> postParameters) {
        try {
            HttpClient client = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost(api_url);
            httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded");
            List<NameValuePair> list = new ArrayList<NameValuePair>();
            Iterator<Entry<String, String>> iterator = postParameters.entrySet().iterator();
            while (iterator.hasNext()) {
                Entry<String, String> elem = (Entry<String, String>) iterator.next();
                list.add(new BasicNameValuePair(elem.getKey(), elem.getValue()));
            }
            if (list.size() > 0) {
                UrlEncodedFormEntity entity = new UrlEncodedFormEntity(list, "utf-8");
                httpPost.setEntity(entity);
            }
            HttpResponse response = client.execute(httpPost);
            return EntityUtils.toString(response.getEntity(), "utf-8");
        } catch (Throwable e) {

        }
        return "";
    }

    private static String postJSON(String api_url, String tokenStr, String pushStr) throws Exception {
        HttpClient client = new DefaultHttpClient();
        HttpPost httpPost = new HttpPost(api_url);
        httpPost.addHeader("Authorization", "Bearer " + tokenStr);
        httpPost.addHeader("Content-Type", "application/json");

        StringEntity se = new StringEntity(pushStr, "utf-8");
        se.setContentEncoding("utf-8");
        se.setContentType("application/json");// 发送json数据需要设置contentType
        httpPost.setEntity(se);

        HttpResponse response = client.execute(httpPost);
        return EntityUtils.toString(response.getEntity(), "utf-8");
    }

}
