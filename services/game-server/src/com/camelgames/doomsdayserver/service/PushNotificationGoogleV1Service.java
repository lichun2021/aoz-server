package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.configs.GooglePayInfoConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.camelgames.tools.JsonUtils;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.CacheLoader.InvalidCacheLoadException;
import com.google.common.cache.LoadingCache;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class PushNotificationGoogleV1Service {
    private static final String BASE_URL = "https://fcm.googleapis.com";
    private static final String[] SCOPES = {"https://www.googleapis.com/auth/firebase.messaging"};
    private final SimpleDateFormat dateFormat = new SimpleDateFormat();
    private static final LoadingCache<String, GoogleCredentials> tokenCache = CacheBuilder.newBuilder().expireAfterAccess(60, TimeUnit.MINUTES).build(new CacheLoader<String, GoogleCredentials>() {
        @Override
        public GoogleCredentials load(String key) {
            try {
                GooglePayInfoConf conf = GooglePayInfoConf.getPayInfo(key);
                if (conf == null || conf.getFcmJson() == null) {
                    return null;
                }
                GoogleCredentials googleCredentials = GoogleCredentials.fromStream(new FileInputStream(conf.getFcmJson())).createScoped(Arrays.asList(SCOPES));
                return googleCredentials;
            } catch (Exception e) {
                LoggerService.error("Send notification to Firebase refreshAccessToken error, channel=" + key, e);
                return null;
            }
        }
    });

    private GooglePayInfoConf getCredentialsFile(String channel) {
        return GooglePayInfoConf.getPayInfo(channel);
    }

    private String getProjectId(String channel) {
        GooglePayInfoConf conf = getCredentialsFile(channel);
        return conf == null ? null : conf.getFcmProjectId();
    }

    private String getSendUrl(String channel) {
        String projectId = getProjectId(channel);
        return BASE_URL + "/v1/projects/" + projectId + "/messages:send";
    }

    // 使用凭据来创建访问令牌
    private String getAccessToken(String channel) throws Exception {
        try {
            GoogleCredentials googleCredentials = tokenCache.get(channel);
            googleCredentials.refreshIfExpired();
            AccessToken token = googleCredentials.getAccessToken();
            return token.getTokenValue();
        } catch (InvalidCacheLoadException e) {
            LoggerService.error("Send notification to Firebase refreshAccessToken error, channel=" + channel, e);
            return null;
        } catch (Exception e) {
            LoggerService.error("Send notification to Firebase get fcm token from cache error", e);
            return null;
        }

    }

    // 将访问令牌添加到 HTTP 请求标头中
    private HttpURLConnection getConnection(String channel) throws Exception {
        URL url = new URL(getSendUrl(channel));
        HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
        String token = getAccessToken(channel);
        if (token == null) {
            throw new Exception("get token is null channel:" + channel);
        }
        httpURLConnection.setRequestProperty("Authorization", "Bearer " + token);
        httpURLConnection.setRequestProperty("Content-Type", "application/json; UTF-8");
        return httpURLConnection;
    }

    /**
     * Send request to FCM message using HTTP. Encoded with UTF-8 and support
     * special characters.
     *
     * @param fcmMessage Body of the HTTP request.
     * @throws IOException
     */
    private boolean sendMessage(String channel, Map<String, Object> fcmMessage) {
        try {
            HttpURLConnection connection = getConnection(channel);
            connection.setDoOutput(true);
            OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream(), "UTF-8");
            writer.write(JsonUtils.toString(fcmMessage));
            writer.flush();
            writer.close();
            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                String response = inputstreamToString(connection.getInputStream());
                LoggerService.debug("Send notification to Firebase success:" + response);
                // return response;
                return true;
            } else if (responseCode == 404) {
                // 404 token过期或token未注册
                String response = inputstreamToString(connection.getErrorStream());
                LoggerService.debug("Send notification to Firebase channel={} token={} response={}", channel, fcmMessage, response);
                return false;
            } else {
                String response = inputstreamToString(connection.getErrorStream());
                LoggerService.debug("Send notification to Firebase channel={} token={} response={}", channel, fcmMessage, response);
                return false;
            }
        } catch (Exception e) {
            LoggerService.error("Send notification to Firebase channel=" + channel + " token=" + fcmMessage, e);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 构造消息正文
     *
     * @return JSON of notification message.
     */
    private Map<String, Object> buildNotificationMessage(String registrationToken, String title, String body) {

        Map<String, Object> jNotification = new HashMap<String, Object>();
        jNotification.put("title", title);
        jNotification.put("body", body);

        Map<String, Object> jMessage = new HashMap<String, Object>();
        jMessage.put("notification", jNotification);
        jMessage.put("token", registrationToken);

        Map<String, Object> jFcm = new HashMap<String, Object>();
        jFcm.put("message", jMessage);

        return jFcm;
    }

    /**
     * Read contents of InputStream into String.
     *
     * @param inputStream InputStream to read.
     * @return String containing contents of InputStream.
     * @throws IOException
     */
    private String inputstreamToString(InputStream inputStream) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        Scanner scanner = new Scanner(inputStream);
        while (scanner.hasNext()) {
            stringBuilder.append(scanner.nextLine());
        }
        return stringBuilder.toString();
    }

    /**
     * 向FCM发送通知消息，将消息发送到已注册的设备.
     *
     * @throws IOException
     */
    public boolean sendCommonMessage(String channel, String registrationToken, String title, String body) {
        GooglePayInfoConf conf = getCredentialsFile(channel);
        if (conf == null || conf.getFcmJson() == null || conf.getFcmProjectId() == null) {
            return false;
        }
        Map<String, Object> notificationMessage = buildNotificationMessage(registrationToken, title, body);
        LoggerService.debug("Send notification to Firebase notificationMessage {}", notificationMessage);
        // prettyPrint(notificationMessage);
        return sendMessage(channel, notificationMessage);
    }

    public static void main(String[] args) {
        new LoggerService();
        try {
            Sheet sheet = Sheet.readSheet("conf/google_config.xml");
            for (Row row : sheet.getRows()) {
                GooglePayInfoConf.addnewConf(row);
            }
            PushNotificationGoogleV1Service v1Service = new PushNotificationGoogleV1Service();
            String registrationToken = "chscsJRnTCq4XTyp3nxu6F:APA91bEolW2ME_Z9VE0OyjQTAc_DKHgUj1Ir1jMoD-VAWf9iaZtWopHj5ghQXzqDXFDhWqDyfK5tfVn2g4FuwrHDpL3keBxXSrNZmMpI8UqD6_g-uf0HZsNJS0rBL24KhJLLSto0xZE4";
            v1Service.sendCommonMessage("camel_google", registrationToken, "test", "哈哈哈哈哈哈哈哈哈哈哈哈好");
           // v1Service.sendCommonMessage("camel_google", registrationToken, "test", "测试内容2");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
