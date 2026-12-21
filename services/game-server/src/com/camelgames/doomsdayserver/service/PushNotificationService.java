package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.OfflineMsg;
import com.camelgames.doomsdayserver.bean.PushToken;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GooglePayInfoConf;
import com.camelgames.doomsdayserver.configs.IOSApnConfig;
import com.camelgames.doomsdayserver.configs.OfflineConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.getui.GeTuiPushManager;
import com.camelgames.doomsdayserver.service.huawei.HuaWeiPushService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.google.common.base.Strings;
import javapns.devices.implementations.basic.BasicDevice;
import javapns.notification.AppleNotificationServerBasicImpl;
import javapns.notification.PushNotificationManager;
import javapns.notification.PushNotificationPayload;
import javapns.notification.PushedNotification;
import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.net.URL;
import java.text.MessageFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class PushNotificationService {
    public static PushNotificationService instance;
    protected GameStorageManager storageManager;
    private static ConcurrentHashMap<String, PushNotificationManager> iosPushManagerMap = new ConcurrentHashMap<String, PushNotificationManager>();
    private static final ConcurrentHashMap<String, String> skippedIosApnKeyFiles = new ConcurrentHashMap<String, String>();

    interface ApnsManagerConnector {
        PushNotificationManager connect(String keyFile, String password, boolean production) throws Exception;
    }

    static volatile ApnsManagerConnector apnsManagerConnector = new ApnsManagerConnector() {
        @Override
        public PushNotificationManager connect(String keyFile, String password, boolean production) throws Exception {
            PushNotificationManager pushManager = new PushNotificationManager();
            pushManager.initializeConnection(new AppleNotificationServerBasicImpl(keyFile, password, production));
            return pushManager;
        }
    };
    public static final int load_off_line_msg_count = 100;
    static ExecutorService iosScheduleExecutor = Executors.newScheduledThreadPool(1);
    static ExecutorService googleScheduleExecutor = Executors.newScheduledThreadPool(4);
    static ExecutorService huaWeiScheduleExecutor = Executors.newScheduledThreadPool(4);
    static ExecutorService geTuiScheduleExecutor = Executors.newScheduledThreadPool(4);
    AtomicInteger inc = new AtomicInteger(0);
    Proxy fcmProxy;
    private PushNotificationGoogleV1Service googleV1Service;

    public PushNotificationService() {
        instance = this;
        googleV1Service = new PushNotificationGoogleV1Service();
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(PushToken iosApn) {
        storageManager.create(iosApn);
    }

    public void update(PushToken iosApn) {
        storageManager.update(iosApn);
    }

    public void delete(PushToken iosApn) {
        storageManager.delete(iosApn);

    }

    public void updateApnToken(long userId, String apnToken) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        PushToken apn = getIosApn(user.getId());
        if (apn == null) {
            apn = new PushToken();
            apn.setId(user.getId());
            apn.setApnToken(apnToken);
            create(apn);
            SSOService.instance.updateUserAccount(userId);
        } else if (!StringUtils.equals(apn.getApnToken(), apnToken)) {
            apn.setApnToken(apnToken);
            update(apn);
            SSOService.instance.updateUserAccount(userId);
        }
    }

    public void updateGcmToken(long userId, String gcmToken) {
        if (StringUtils.equals(gcmToken, "null")) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        PushToken apn = getIosApn(user.getId());
        if (apn == null) {
            apn = new PushToken();
            apn.setId(user.getId());
            apn.setGcmToken(gcmToken);
            create(apn);
            SSOService.instance.updateUserAccount(userId);
        } else if (!StringUtils.equals(apn.getGcmToken(), gcmToken)) {
            apn.setGcmToken(gcmToken);
            update(apn);
            SSOService.instance.updateUserAccount(userId);
        }
    }

    public void updateHuaWeiToken(final long userId, final String huaweiToken) {
        if (Strings.isNullOrEmpty(huaweiToken)) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        PushToken apn = getIosApn(user.getId());
        if (apn == null) {
            apn = new PushToken();
            apn.setId(user.getId());
            apn.setHuaweiToken(huaweiToken);
            create(apn);
        } else if (!StringUtils.equals(apn.getHuaweiToken(), huaweiToken)) {
            apn.setHuaweiToken(huaweiToken);
            update(apn);
        }
    }

    public void updateGeTuiToken(final long userId, final String geTuiToken) {
        if (Strings.isNullOrEmpty(geTuiToken)) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        PushToken apn = getIosApn(user.getId());
        if (apn == null) {
            apn = new PushToken();
            apn.setId(user.getId());
            apn.setGeTuiToken(geTuiToken);
            create(apn);
        } else if (!StringUtils.equals(apn.getGeTuiToken(), geTuiToken)) {
            apn.setGeTuiToken(geTuiToken);
            update(apn);
        }
    }

    public PushToken getIosApn(long userId) {
        return storageManager.getCross(PushToken.class, userId);
    }

    static boolean isMissingOptionalApnsKeystore(String keyFile) {
        if (StringUtils.isBlank(keyFile)) {
            return true;
        }
        File file = new File(keyFile.trim());
        return !file.exists() || !file.isFile();
    }

    private static boolean isOptionalApnsChannelDisabled(String channel) {
        if (iosPushManagerMap.containsKey(channel)) {
            return false;
        }
        IOSApnConfig conf = ConfigManager.getInstance().getIosApnConfMap().get(channel);
        return conf == null || isMissingOptionalApnsKeystore(conf.getKey());
    }

    public void loadManager() {
        for (String key : ConfigManager.getInstance().getIosApnConfMap().keySet()) {
            IOSApnConfig conf = ConfigManager.getInstance().getIosApnConfMap().get(key);
            if (!iosPushManagerMap.containsKey(key)) {
                String keyFile = conf == null ? null : conf.getKey();
                if (isMissingOptionalApnsKeystore(keyFile)) {
                    String normalizedKey = keyFile == null ? "" : keyFile.trim();
                    String prevLogged = skippedIosApnKeyFiles.put(key, normalizedKey);
                    if (!StringUtils.equals(prevLogged, normalizedKey)) {
                        LoggerService.info("Skip optional iOS APNS init: keystore missing or empty, channel={}, keyfile={}", key, normalizedKey);
                    }
                    continue;
                }
                skippedIosApnKeyFiles.remove(key);
                LoggerService.debug("createPushManager  channel:{} key:{}  pas:{} pro:{}", key, conf.getKey(), conf.getPassword(), conf.isIosProduction());
                PushNotificationManager manager = createPushManager(conf.getKey(), conf.getPassword(), conf.isIosProduction());
                if (manager != null) {
                    iosPushManagerMap.put(key, manager);
                }
            }
        }
    }

    public void init() {
        if (!StringUtils.isEmpty(ConstantConfig.fcmProxyAddr) && ConstantConfig.fcmProxyPort > 0) {
            fcmProxy = new Proxy(Type.SOCKS, new InetSocketAddress(ConstantConfig.fcmProxyAddr, ConstantConfig.fcmProxyPort));
        }
    }

    public void checkAndPushIOSOfflineNotification() {
        loadManager();
    }

    private static PushNotificationManager createPushManager(String keyFile, String password, boolean production) {
        if (isMissingOptionalApnsKeystore(keyFile)) {
            LoggerService.info("Skip optional iOS APNS init: keystore missing or empty, keyfile={}", keyFile == null ? "" : keyFile.trim());
            return null;
        }
        try {
            return apnsManagerConnector.connect(keyFile, password, production);
        } catch (Exception e) {
            LoggerService.error("init ios push notification manager error, keyfile={}, password={}, production={}", keyFile, password, production);
            LoggerService.error("init ios push notification manager error.", e);
            return null;
        }
    }

    public boolean canPush(UserInfo user) {
        PushToken pushToken = this.getIosApn(user.getId());
        if (pushToken != null) {
            if (!Strings.isNullOrEmpty(pushToken.getHuaweiToken())) {
                return true;
            }
            if (!Strings.isNullOrEmpty(pushToken.getGeTuiToken())) {
                return true;
            }
            if (StringUtils.contains(user.getLoginChannel(), "ios")) {
                return !StringUtils.isEmpty(pushToken.getApnToken());
            } else if (StringUtils.contains(user.getLoginChannel(), "google") || StringUtils.contains(user.getLoginChannel(), "camel_onestore")) {
                return !StringUtils.isEmpty(pushToken.getGcmToken());
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void pushNotification(final UserInfo user, OfflineMsg noticeInfo, boolean openSound) {
        try {
            // if (AccountService.instance.isValidToPush(user)) {
            OfflineConf conf = ConfigManager.getInstance().getOfflineTextConfMap().get(noticeInfo.getNoticeId());
            final String title = new MessageFormat(conf.getTitle().getText(user.getLanguage())).format(noticeInfo.getTitle());
            final String content = new MessageFormat(conf.getContent().getText(user.getLanguage())).format(noticeInfo.getContent());
            PushToken pushToken = this.getIosApn(user.getId());
            if (StringUtils.contains(user.getLoginChannel(), "ios")) {
                pushToIosApnServer(user.getLoginChannel(), pushToken.getApnToken(), title, "(" + user.getName() + ")" + content, openSound);
            } else if (StringUtils.contains(user.getLoginChannel(), "google")  || StringUtils.contains(user.getLoginChannel(), "camel_onestore")) {
                if (ServerUtility.compare(user.getClientVersion(), "1.1.1") >= 0) {
                    pushToGoogleFcmServer(user.getLoginChannel(), pushToken.getGcmToken(), title, "(" + user.getName() + ")" + content, openSound);
                } else {
                    pushToGoogleGcmServer(user.getLoginChannel(), pushToken.getGcmToken(), title, "(" + user.getName() + ")" + content, openSound);
                }
            }
            pushToHuaWeiServer(user.getId(), user.getLoginChannel(), pushToken.getHuaweiToken(), title, "(" + user.getName() + ")" + content);
            pushToGeTuiServer(user.getLoginChannel(), pushToken.getGeTuiToken(), title, "(" + user.getName() + ")" + content, (int) noticeInfo.getNoticeId());
            // }
        } catch (Exception e) {
            LoggerService.error("push ios notification error", e);
        }
    }

    public void pushNotification(final UserInfo user, String title, String content, boolean openSound, ServerEnums.NoticeType noticeType) {
        try {
            PushToken pushToken = this.getIosApn(user.getId());
            if (StringUtils.contains(user.getLoginChannel(), "ios")) {
                pushToIosApnServer(user.getLoginChannel(), pushToken.getApnToken(), title, "(" + user.getName() + ")" + content, openSound);
            } else if (StringUtils.contains(user.getLoginChannel(), "google") || StringUtils.contains(user.getLoginChannel(), "camel_onestore")) {
                if (ServerUtility.compare(user.getClientVersion(), "1.1.1") >= 0) {
                    pushToGoogleFcmServer(user.getLoginChannel(), pushToken.getGcmToken(), title, "(" + user.getName() + ")" + content, openSound);
                } else {
                    pushToGoogleGcmServer(user.getLoginChannel(), pushToken.getGcmToken(), title, "(" + user.getName() + ")" + content, openSound);
                }
            }
            pushToHuaWeiServer(user.getId(), user.getLoginChannel(), pushToken.getHuaweiToken(), title, "(" + user.getName() + ")" + content);
            pushToGeTuiServer(user.getLoginChannel(), pushToken.getGeTuiToken(), title, "(" + user.getName() + ")" + content, noticeType.id());
            // }
        } catch (Exception e) {
            LoggerService.error("push ios notification error", e);
        }
    }

    static boolean isBlankOrPlaceholderApiKey(String apiKey) {
        if (StringUtils.isBlank(apiKey)) {
            return true;
        }
        String trimmed = apiKey.trim();
        return trimmed.regionMatches(true, 0, "REDACTED_", 0, 9);
    }

    private void pushToGoogleGcmServer(final String channel, final String token, final String title, final String content, final boolean openSound) {
        if (StringUtils.isEmpty(channel) || StringUtils.isEmpty(token) || StringUtils.isEmpty(title) || StringUtils.isEmpty(content))
            return;
        if (isBlankOrPlaceholderApiKey(ConstantConfig.gcm_api_key)) {
            LoggerService.debug("Skip google gcm push: empty or placeholder gcm_api_key for channel={}", channel);
            return;
        }
        googleScheduleExecutor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    String apiKey = ConstantConfig.gcm_api_key;
                    if (isBlankOrPlaceholderApiKey(apiKey)) {
                        LoggerService.debug("Skip google gcm push: empty or placeholder gcm_api_key for channel={}", channel);
                        return;
                    }

                    JSONObject jGcmData = new JSONObject();
                    JSONObject jData = new JSONObject();
                    jData.put("id", inc.incrementAndGet());
                    jData.put("c", content);
                    jData.put("t", title);
                    if (openSound) {
                        jData.put("ise", false);
                    }
                    jGcmData.put("to", token);
                    jGcmData.put("data", jData);

                    URL url = new URL("https://android.googleapis.com/gcm/send");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestProperty("Authorization", "key=" + apiKey.trim());
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setRequestMethod("POST");
                    conn.setDoOutput(true);
                    OutputStream outputStream = conn.getOutputStream();
                    outputStream.write(jGcmData.toString().getBytes());
                    outputStream.flush();
                    InputStream inputStream = conn.getInputStream();
                    String resp = IOUtil.toString(inputStream);
                    System.out.println(resp);
                } catch (Exception e) {
                    LoggerService.error("send gcm failed:" + e.getMessage());
                }
            }
        });
    }

    public static void main(String[] argv) throws Exception {
        // PushNotificationService service = new PushNotificationService();
        // service.pushToGoogleGcmServer("camel_google",
        // "cDWWNe9k2pQ:APA91bHLNAZu_DJjDFMdxNdVQ87aDYEDBkRdpKy6S8HctNN2jH-GxTEEJOPb-wq0cKuWoeJ7zKmYNbJiTgTYyX88kaVHj948IwjdEEVpwz8dzSzDaArgAA8xrLbcmNS8Bh4GXwAFhXps",
        // "男人", "我是老男人！");

        // service.pushToIosApnServer("camel_ios",
        // "72190430879407bb17863b5566a7bc08b994722a9f226b44e7f2e11aaa6ac243",
        // "hello", "aaa");
        PushNotificationManager pushManager = createPushManager("conf/aps_production.p12", "Qwer1234", true);

        if (pushManager != null) {
            try {
                PushNotificationPayload payLoad = new PushNotificationPayload();
                payLoad.addCustomAlertActionLocKey("Open App");
                payLoad.addCustomAlertLocKey("hdldllslsl");
                payLoad.addBadge(1); // 角标个数
                payLoad.addSound("default");
                PushedNotification pn = pushManager.sendNotification(new BasicDevice("72190430879407bb17863b5566a7bc08b994722a9f226b44e7f2e11aaa6ac243"), payLoad);
                System.out.println(pn.isSuccessful());
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void pushToIosApnServer(final String channel, final String token, final String title, final String content, final boolean openSound) {
        if (StringUtils.isEmpty(channel) || StringUtils.isEmpty(token) || StringUtils.isEmpty(title) || StringUtils.isEmpty(content))
            return;
        if (isOptionalApnsChannelDisabled(channel)) {
            LoggerService.debug("Skip iOS APNS push: optional keystore missing or unconfigured for channel={}", channel);
            return;
        }

        iosScheduleExecutor.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                boolean success = false;
                PushNotificationManager pushManager = iosPushManagerMap.get(channel);
                if (pushManager != null) {
                    synchronized (pushManager) {
                        try {
                            PushNotificationBigPayload payLoad = new PushNotificationBigPayload();
                            payLoad.addCustomAlertActionLocKey("Open App");
                            payLoad.addCustomAlertLocKey(content);
                            payLoad.addBadge(1); // 角标个数
                            if (openSound) {
                                payLoad.addSound("default");
                            }
                            payLoad.setExpiry(3600);

                            PushedNotification pn = pushManager.sendNotification(new BasicDevice(token), payLoad);
                            success = pn.isSuccessful();
                            LoggerService.debug("push ios notification channel:{} message :{}, {} to {}  result:{}", channel, title, content, token, pn.toString());
                            if (!success) {
                                LoggerService.error("ios notification push managerreconnect, channel {} token {} result: {}", channel, token, pn.toString());
                                pushManager.stopConnection();
                                pushManager.initializePreviousConnection();
                            }
                        } catch (Exception e) {
                            LoggerService.error("push ios notification message :" + title + ", " + content + " to " + token + " error.", e);
                            LoggerService.debug("push ios notification message :" + title + ", " + content + " to " + token + " error.", e);
                        }
                    }
                } else if (isOptionalApnsChannelDisabled(channel)) {
                    LoggerService.debug("Skip iOS APNS push: optional keystore missing or unconfigured for channel={}", channel);
                } else {
                    LoggerService.error("push ios notification error not found manager channel :" + channel);
                }
            }
        });
    }

    public void pushToGoogleFcmServer(final String channel, final String token, final String title, final String content, final boolean openSound) {
        if (StringUtils.isEmpty(channel) || StringUtils.isEmpty(token) || StringUtils.isEmpty(title) || StringUtils.isEmpty(content))
            return;
        googleScheduleExecutor.submit(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    boolean isSendSuccess = googleV1Service.sendCommonMessage(channel, token, title, content);
                    LoggerService.debug("Send notification to Firebase isSendSuccess {}", isSendSuccess);
                    if (isSendSuccess) {
                        return;
                    }
                    GooglePayInfoConf conf = GooglePayInfoConf.getPayInfo(channel);
                    String apiKey = conf != null ? conf.getGcmApiKey() : ConstantConfig.gcm_api_key;
                    if (isBlankOrPlaceholderApiKey(apiKey)) {
                        LoggerService.debug("Skip google fcm push: empty or placeholder gcm_api_key for channel={}", channel);
                        return;
                    }
                    JSONObject jGcmData = new JSONObject();
                    // 老的数据格式.
                    JSONObject jData = new JSONObject();
                    jData.put("id", inc.incrementAndGet());
                    jData.put("c", content);
                    jData.put("t", title);
                    jGcmData.put("data", jData);
                    // 新的数据格式
                    JSONObject notification = new JSONObject();
                    notification.put("body", content);
                    notification.put("title", title);
                    notification.put("sound", "default");
                    jGcmData.put("notification", notification);

                    jGcmData.put("to", token);
                    LoggerService.debug("pushDebug fcm,json={}", jGcmData.toString());
                    URL url = new URL("https://fcm.googleapis.com/fcm/send");
                    conn = (HttpURLConnection) (fcmProxy == null ? url.openConnection() : url.openConnection(fcmProxy));
                    if (conf != null) {
                        conn.setRequestProperty("Authorization", "key=" + apiKey.trim());
                    } else {
                        LoggerService.error("can not find google push config! use default! channel={}, token={}", channel, token);
                        conn.setRequestProperty("Authorization", "key=" + apiKey.trim());
                    }
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setRequestMethod("POST");
                    conn.setFixedLengthStreamingMode(jGcmData.toString().getBytes().length);
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(3000);
                    conn.setReadTimeout(5000);
                    OutputStream outputStream = conn.getOutputStream();
                    outputStream.write(jGcmData.toString().getBytes());
                    outputStream.flush();
                    InputStream inputStream = conn.getInputStream();
                    String resp = IOUtil.toString(inputStream);
                    Map respMap = JsonUtils.fromStringToMap(resp);
                    if (respMap == null) {
                        LoggerService.error("push google fcm res error! convert Json error! res={}", resp);
                    } else {
                        if (respMap.containsKey("success")) {
                            if ((Integer) respMap.get("success") == 1) {
                                LoggerService.debug("push google fcm res:{}", resp);
                            } else {
                                LoggerService.debug("push google fcm res error! push fail! channel={} token={} res={}", channel, token, resp);
                                if (ValveManager.instance.getLogGooglePushError() == 1) {
                                    if (respMap.containsKey("results")) {
                                        LoggerService.error("push google fcm res error! channel={} result={}", channel, (String) respMap.get("result"));
                                    }
                                }
                            }
                        } else {
                            LoggerService.debug("push google fcm res error! push resp not contains success! channel={} res={}", channel, token, resp);
                        }
                    }
                } catch (Exception e) {
                    LoggerService.debug("send fcm failed:", e);
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        });
    }

    private void pushToGeTuiServer(final String loginChannel, final String geTuiToken, final String title, final String content, final int noticeType) {
        if (StringUtils.isEmpty(loginChannel) || StringUtils.isEmpty(geTuiToken) || StringUtils.isEmpty(title) || StringUtils.isEmpty(content))
            return;
        geTuiScheduleExecutor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    GeTuiPushManager.pushToGeTuiServer(loginChannel, geTuiToken, title, content, noticeType);
                } catch (Throwable e) {
                    LoggerService.error("send getui push failed:{}", e.getMessage());
                } finally {
                }
            }
        });
    }

    private void pushToHuaWeiServer(final long userId, final String loginChannel, final String huaWeiToken, final String title, final String content) {
        if (StringUtils.isEmpty(loginChannel) || StringUtils.isEmpty(huaWeiToken) || StringUtils.isEmpty(title) || StringUtils.isEmpty(content))
            return;
        huaWeiScheduleExecutor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    HuaWeiPushService.instance.pushToHuaWeiServer(userId, huaWeiToken, title, content);
                } catch (Throwable e) {
                    LoggerService.error("send huaweu push failed:{}", e.getMessage());
                } finally {
                }
            }
        });
    }
}


class PushNotificationBigPayload extends PushNotificationPayload {

    /* Maximum total length (serialized) of a payload */
    private static final int MAXIMUM_PAYLOAD_LENGTH = 512;

    /**
     * Return the maximum payload size in bytes.
     * For APNS payloads, since iOS8, this method returns 2048.
     *
     * @return the maximum payload size in bytes (2048)
     */
    @Override
    public int getMaximumPayloadSize() {
        return MAXIMUM_PAYLOAD_LENGTH;
    }

    public static PushNotificationBigPayload complex() {
        return new PushNotificationBigPayload();
    }

    public static PushNotificationBigPayload fromJSON(String rawJSON) throws JSONException {
        return new PushNotificationBigPayload(rawJSON);
    }

    public PushNotificationBigPayload() {
        super();
    }

    public PushNotificationBigPayload(String rawJSON) throws JSONException {
        super(rawJSON);
    }
}
