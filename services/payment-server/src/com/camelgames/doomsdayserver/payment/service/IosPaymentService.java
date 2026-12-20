package com.camelgames.doomsdayserver.payment.service;

import com.camelgames.doomsdayserver.payment.bean.IosVerifyConfig;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Base64;
import com.google.common.io.ByteStreams;
import io.jsonwebtoken.Jwts;
import sun.net.www.protocol.https.HttpsURLConnectionImpl;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class IosPaymentService {
    public static IosPaymentService instance = new IosPaymentService();
    Map<Integer, IosVerifyConfig> iosConfigMap = new ConcurrentHashMap<>();
    public static final int CONNECTION_TIMEOUT = 10000;

    private IosPaymentService() {
    }

    public static void main(String[] args) throws Exception {
        IosVerifyConfig config = new IosVerifyConfig();
        config.setBundleId("com.camelgames.aoz");
//        config.setBundleId("com.camelgames.aoz.zh");
        config.setIosType(1);
        config.setIssuerId("6bb122a0-73af-4e64-8d98-fc5de93d4bec");
//        config.setIssuerId("69a6de8f-caca-47e3-e053-5b8c7c11a4d1");
        config.setKid("RHS9JB8L8C");
//        config.setKid("8DUCXB4M7U");
        config.setKeyFile("conf/ios/aoz_private_key.p8");
//        config.setKeyFile("conf/ios/aoz_private_key_cn.p8");
        PrivateKey key = getPrivateKey(config.getKeyFile());
        config.setPrivateKey(key);
        String token = IosPaymentService.prepareJwtTokenFor30Min(config);

//        String[] arr = new String[] { "550001484494181" };
        String[] arr = new String[] { "MTK603FKQW" };
        Set<String> countrySet = new HashSet<>();
        for (String transactionId : arr) {
            long userId = -1;
//            ServerResponseData responseData = fetchUrl("https://api.storekit.itunes.apple.com/inApps/v1/transactions/" + transactionId, token, userId);
            List<ServerResponseData> datas = fetchUrlForLookup("https://api.storekit.itunes.apple.com/inApps/v1/lookup/" + transactionId, token, userId);
            //            System.out.println(JsonUtils.toString(responseData));
            if (datas != null) {
                for (ServerResponseData responseData : datas) {
                    countrySet.add(responseData.transactionInfo.get("transactionId").toString());
                }
            }
        }
        System.out.println(JsonUtils.toString(countrySet));

    }

    private static void lookupTransaction(String orderId) throws Exception {
        URL u = new URL("https://api.storekit.itunes.apple.com/inApps/v1/lookup/" + orderId);
        URLConnection uc = u.openConnection();
        uc.setDoOutput(true);
        uc.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        BufferedReader in = new BufferedReader(new InputStreamReader(uc.getInputStream()));
        String line = null;
        StringBuilder sb = new StringBuilder();
        while ((line = in.readLine()) != null) {
            sb.append(line);
        }
        in.close();
        System.out.println(sb.toString());
    }

    public static PrivateKey getPrivateKey(String filename) throws Exception {

        String algorithm = "EC";
        String content = FileUtils.readAllText(filename);
        try {
            String privateKey = content.replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "").replaceAll("\\s+", "");
            KeyFactory kf = KeyFactory.getInstance(algorithm);
            return kf.generatePrivate(new PKCS8EncodedKeySpec(Base64.decode(privateKey)));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Java did not support the algorithm:" + algorithm, e);
        } catch (InvalidKeySpecException e) {
            throw new RuntimeException("Invalid key format");
        }
    }

    public void addIosConfig(IosVerifyConfig config) {
        try {
            LoggerService.debug("add ios appstore verify config {},{}", config.getIosType(), config.getBundleId(), config.getKeyFile());
            IosVerifyConfig oldConfig = getIosConfig(config.getIosType());
            if (oldConfig != null && oldConfig.isEqual(config)) {
                return;
            }
            PrivateKey key = getPrivateKey(config.getKeyFile());
            config.setPrivateKey(key);
            iosConfigMap.put(config.getIosType(), config);
        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.error("add ios config error ", e);
            throw new RuntimeException();
        }
    }

    private IosVerifyConfig getIosConfig(int id) {
        return iosConfigMap.get(id);
    }

    public List<Integer> getIOSConfigType() {
        return new ArrayList<>(iosConfigMap.keySet());
    }

    //如果是cn用户使用国际包支付将出现丢单,这种情况不予处理
    public ServerResponseData getTransactionInfo(String transactionId, int iosType, long userId) throws Exception {
        com.camelgames.PaymentDelivery.requireExternal();
        IosVerifyConfig config = getIosConfig(iosType);
        if (config == null) {
            LoggerService.error("can not find ios bundle type {},{},{}", iosType, transactionId, userId, new RuntimeException());
            return null;
        }

        String token = prepareJwtTokenFor30Min(config);
        ServerResponseData responseData = fetchUrl("https://api.storekit.itunes.apple.com/inApps/v1/transactions/" + transactionId, token, userId);
        if (responseData.responseCode == 404) {
            //尝试沙盒地址
            LoggerService.debug("get transaction info error {},user:{} check sandbox", transactionId, userId);
            responseData = fetchUrl("https://api.storekit-sandbox.itunes.apple.com/inApps/v1/transactions/" + transactionId, token, userId);
        }
        if (responseData == null || responseData.responseCode != 200) {
            LoggerService.error("get transactionInfo error user:{},iosType:{},transactionId:{},code{}", userId, iosType, transactionId, responseData == null ? null : responseData.responseCode,
                    new RuntimeException());

        }
        return responseData;
    }

    public List<ServerResponseData> lookupOrderInfo(String transactionId, int iosType) throws Exception {
        com.camelgames.PaymentDelivery.requireExternal();
        IosVerifyConfig config = getIosConfig(iosType);
        if (config == null) {
            LoggerService.error("can not find ios bundle type {},{}", iosType, transactionId, new RuntimeException());
            return null;
        }
        String token = prepareJwtTokenFor30Min(config);
        List<ServerResponseData> datas = fetchUrlForLookup("https://api.storekit.itunes.apple.com/inApps/v1/lookup/" + transactionId, token, -1);
        if (datas == null) {
            //尝试沙盒地址
            LoggerService.debug("lookup transaction info error {} check sandbox", transactionId);
            datas = fetchUrlForLookup("https://api.storekit-sandbox.itunes.apple.com/inApps/v1/lookup/" + transactionId, token, -1);
        }
        if (datas == null) {
            LoggerService.error("lookup transactionInfo error iosType:{}, transactionId:{}", iosType, transactionId, new RuntimeException());
            return null;
        }
        return datas;
    }

    private static final List<ServerResponseData> fetchUrlForLookup(String urlToFetch, String token, long userId) throws Exception {
        long startTime = Time.nowLong();
        URL url = new URL(urlToFetch);
        URLConnection urlCon = url.openConnection();
        urlCon.setRequestProperty("Authorization", "Bearer " + token);
        urlCon.setReadTimeout(CONNECTION_TIMEOUT);
        urlCon.setUseCaches(false);
        InputStream in = null;
        List<ServerResponseData> ret = null;
        try {
            int responseCode = ((HttpsURLConnectionImpl) urlCon).getResponseCode();
            if (responseCode == 200) {
                ret = new ArrayList<>();
                in = urlCon.getInputStream();
                byte[] bytes = ByteStreams.toByteArray(in);
                String jsonData = new String(bytes, StandardCharsets.UTF_8);
                Map<String, Object> map = JsonUtils.fromStringToMap(jsonData);
                List<String> signedTransactions = (List<String>) map.get("signedTransactions");
                for (String str : signedTransactions) {
                    String[] arr = str.split("\\.");
                    String transactionInfoStr = new String(Base64.decode(arr[1]));
                    Map<String, Object> transactionInfo = JsonUtils.fromStringToMap(transactionInfoStr);
                    ServerResponseData data = new ServerResponseData();
                    data.transactionInfo = transactionInfo;
                    ret.add(data);
                    LoggerService.debug("appstore get transactionInfo user:{},transactionInfo:{}", userId, transactionInfoStr);
                }
            }
            LoggerService.debug("fetchUrlForLookup useTime:{},userId:{}", Time.nowLong() - startTime, userId);
        } catch (Throwable e) {
            LoggerService.error("fetchUrlForLookup exception userId:{},url:{}", userId, urlToFetch, e);
        } finally {
            if (in != null) {
                in.close();
            }
        }
        return ret;
    }

    private static final ServerResponseData fetchUrl(String urlToFetch, String token, long userId) throws Exception {
        long startTime = Time.nowLong();
        URL url = new URL(urlToFetch);
        URLConnection urlCon = url.openConnection();
        urlCon.setRequestProperty("Authorization", "Bearer " + token);
        urlCon.setReadTimeout(CONNECTION_TIMEOUT);
        urlCon.setUseCaches(false);
        InputStream in = null;
        ServerResponseData ret = null;
        try {
            int responseCode = ((HttpsURLConnectionImpl) urlCon).getResponseCode();
            ret = new ServerResponseData();
            if (responseCode == 200) {
                in = urlCon.getInputStream();
                byte[] bytes = ByteStreams.toByteArray(in);
                String jsonData = new String(bytes, StandardCharsets.UTF_8);
                ret.responseCode = responseCode;
                String[] arr = jsonData.split("\\.");
                String transactionInfoStr = new String(Base64.decode(arr[1]));
                Map<String, Object> transactionInfo = JsonUtils.fromStringToMap(transactionInfoStr);
                ret.transactionInfo = transactionInfo;
                LoggerService.debug("appstore get transactionInfo user:{},transactionInfo:{}", userId, transactionInfoStr);
            } else {
                ret.responseCode = responseCode;
            }
            LoggerService.debug("fetchUrl useTime:{},userId:{}", Time.nowLong() - startTime, userId);
        } catch (Throwable e) {
            LoggerService.error("fetchUrl exception userId:{},url:{}", userId, urlToFetch, e);
        } finally {
            if (in != null) {
                in.close();
            }
        }
        return ret;
    }

    private static final String prepareJwtTokenFor30Min(IosVerifyConfig config) throws Exception {
        long unixTime = Time.nowInt();
        Map<String, Object> claims = new HashMap<>();
        claims.put("iss", config.getIssuerId());
        claims.put("iat", unixTime);
        claims.put("exp", (unixTime + (60 * 30)));
        claims.put("aud", "appstoreconnect-v1");
        claims.put("bid", config.getBundleId());
        Map<String, Object> headers = new HashMap<>();
        headers.put("alg", "ES256");
        headers.put("typ", "JWT");
        headers.put("kid", config.getKid());
        @SuppressWarnings("deprecation") //
        String token = Jwts.builder().setHeader(headers).setClaims(claims).signWith(io.jsonwebtoken.SignatureAlgorithm.ES256, config.getPrivateKey()).compact();
        return token;
    }

    public static class ServerResponseData {
        // https://developer.apple.com/documentation/appstoreserverapi/get_transaction_info
        //404 没有订单
        //429  api频率限制
        //401 Unauthorized
        //400 Bad Request
        //500 Internal Server Error
        public int responseCode;
        public Map<String, Object> transactionInfo;
    }
}
