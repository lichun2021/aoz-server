package com.camelgames.doomsdayserver.service.getui;

import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.JsonUtil;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import org.apache.commons.io.IOUtil;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class GeTuiPushManager {

    private final static AtomicLong AutoIdx = new AtomicLong(1000);

    private static Map<String, GeTuiPushManager> managerMap = Maps.newHashMap();

    static {
        /*GeTuiPushManager baiduMan = new GeTuiPushManager("//TODO", "//TODO", "jZ2rxva5Ez9NbZh3gfMpp8");
        managerMap.put("camel_cn_taptap", baiduMan);*/

        GeTuiPushManager otherMan = new GeTuiPushManager("AMRAlB23Qo5DwuDVnYtAJ6", "dJQOxLbwDm5RO8LshXCwd1", "7RC756UbB37yKQH2ciPHe3");
        GeTuiPushManager yuyiMan = new GeTuiPushManager("02st7S90Ad58ASzEihxj81", "640expOc0VAYnn5RZwvCa", "LGBuGvz5Lb6RAqtNrBGl92");
        for (String channel : ChannelUtil.getCNGoogleChannel()) {
            if (channel.equalsIgnoreCase(ChannelUtil.camel_google_yuyitt)) {
                managerMap.put(channel, yuyiMan);
            } else {
                managerMap.put(channel, otherMan);
            }
        }
    }

    public synchronized static void pushToGeTuiServer(String loginChannel, String geTuiToken, String title, String content, int noticeType) {
        GeTuiPushManager man = managerMap.get(loginChannel);
        if (man != null) {
            man.pushToGeTuiServer(geTuiToken, title, content, noticeType);
        }
    }

    private String getui_appid;
    private String getui_appkey;
    private String getui_mastersecret;

    public GeTuiPushManager(String appid, String appkey, String mastersecret) {
        this.getui_appid = appid;
        this.getui_appkey = appkey;
        this.getui_mastersecret = mastersecret;
    }

    private String authToken = "";
    private long expireTime = 0;

    private synchronized void checkGeTuiAuthToken() {
        long now = Time.nowLong();
        if (expireTime < now) {
            authToken = "";
            expireTime = 0;
        }
        if (!Strings.isNullOrEmpty(authToken)) {
            return;
        }
        String newAuthToken = "";
        long newExpireTime = 0l;
        HttpURLConnection conn = null;
        try {
            // 老的数据格式.
            JSONObject authkeyData = new JSONObject();
            authkeyData.put("sign", getSHA256StrJava(getui_appkey + now + getui_mastersecret));
            authkeyData.put("timestamp", now);
            authkeyData.put("appkey", getui_appkey);

            URL url = new URL("https://restapi.getui.com/v1/" + getui_appid + "/auth_sign");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestMethod("POST");
            conn.setFixedLengthStreamingMode(authkeyData.toString().getBytes().length);
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(5000);
            conn.setDoOutput(true);
            OutputStream outputStream = conn.getOutputStream();
            outputStream.write(authkeyData.toString().getBytes());
            outputStream.flush();
            InputStream inputStream = conn.getInputStream();
            String resp = IOUtil.toString(inputStream);
            Map<String, String> respMap = JsonUtil.jsonStrToMap(resp);
            if (respMap.containsKey("auth_token")) {
                newAuthToken = respMap.get("auth_token");
                newExpireTime = Long.parseLong(respMap.get("expire_time"));
            }
        } catch (Throwable e) {

        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        authToken = newAuthToken;
        expireTime = newExpireTime;
    }

    private synchronized void pushToGeTuiServer(String geTuiToken, String title, String content, int noticeType) {
        checkGeTuiAuthToken();
        String resp = "";
        HttpURLConnection conn = null;
        try {
            JSONObject jGcmData = new JSONObject();

            // 老的数据格式.
            JSONObject jData = new JSONObject();
            jData.put("appkey", getui_appkey);
            jData.put("is_offline", true);
            jData.put("msgtype", "notification");
            jData.put("offline_expire_time", 86400000);
            jGcmData.put("message", jData);

            // 新的数据格式
            JSONObject notification = new JSONObject();

            JSONObject styleObj = new JSONObject();
            styleObj.put("type", "0");
            styleObj.put("title", title);
            styleObj.put("text", content);
            styleObj.put("is_ring", true);
            styleObj.put("is_vibrate", true);
            styleObj.put("is_clearable", true);
            notification.put("style", styleObj);
            notification.put("transmission_type", true);

            jGcmData.put("notification", notification);
            jGcmData.put("cid", geTuiToken);

            long now = Time.nowLong();
            jGcmData.put("requestid", "" + now + (AutoIdx.get() + now));

            LoggerService.debug("pushDebug fcm,json={}", jGcmData.toString());
            URL url = new URL("https://restapi.getui.com/v1/" + getui_appid + "/push_single");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("authtoken", authToken);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestMethod("POST");
            conn.setFixedLengthStreamingMode(jGcmData.toString().getBytes().length);
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(5000);
            conn.setDoOutput(true);
            OutputStream outputStream = conn.getOutputStream();
            outputStream.write(jGcmData.toString().getBytes());
            outputStream.flush();
            InputStream inputStream = conn.getInputStream();
            resp = IOUtil.toString(inputStream);
        } catch (Throwable e) {

        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        LoggerService.debug("push getui user_token:{} auth_token:{} auth_token_expire:{} res:{} title:{} content:{}", geTuiToken, authToken, expireTime, resp, title, content);
    }

    public static void main(String[] args) {
        String title = "小师傅捏脚不搓澡2";
        String content = "大师傅搓澡不捏脚2";
        String geTuiToken = "96f67cc33abc79bcbef8737d4d5e73e1";
        GeTuiPushManager.pushToGeTuiServer("camel_cn_google", geTuiToken, title, content, 4);
        System.out.println();
    }

    /**
     * 利用java原生的摘要实现SHA256加密
     */
    public static String getSHA256StrJava(String str) {
        MessageDigest messageDigest;
        String encodeStr = "";
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(str.getBytes("UTF-8"));
            encodeStr = byte2Hex(messageDigest.digest());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return encodeStr;
    }

    private static String byte2Hex(byte[] bytes) {
        StringBuffer stringBuffer = new StringBuffer();
        String temp = null;
        for (int i = 0; i < bytes.length; i++) {
            temp = Integer.toHexString(bytes[i] & 0xFF);
            if (temp.length() == 1) {
                // 1得到一位的进行补0操作
                stringBuffer.append("0");
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }

}
