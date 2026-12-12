package com.camelgames.doomsdayserver.platformbind.channel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.util.Base64;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.net.ssl.HttpsURLConnection;

import com.camelgames.ChannelUtil;
import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;

public class PlatformBindGameCenter {

    private static ConcurrentHashMap<String, PublicKey> appgcMap = new ConcurrentHashMap<String, PublicKey>();;

    private static PublicKey getAppgcKey(String publicKeyUrl, StringBuilder log) {
        if (!appgcMap.containsKey(publicKeyUrl)) {
            loadAppgcKey(publicKeyUrl, log);
        }
        return appgcMap.get(publicKeyUrl);
    }

    public static String appgc(long userId, String token, String loginChanel, StringBuilder log) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(token)) {
            return channelUserId;
        }
        boolean verify = false;
        String playerId = "";
        try {
            Map m = JsonUtils.fromStringToMap(token);
            String publicKeyUrl = m.get("PublicKeyUrl").toString();
            String signature = m.get("Signature").toString();
            String salt = m.get("Salt").toString();
            long timestamp = (Long) m.get("Timestamp");
            playerId = m.get("PlayerId").toString();

            String bundleId = "com.camelgames.aoz";
            if (loginChanel.equalsIgnoreCase(ChannelUtil.camel_ios_cn)) {
                bundleId = "com.camelgames.aoz.zh";
            } else if (loginChanel.equalsIgnoreCase(ChannelUtil.camel_ios_arab)) {
                bundleId = "com.camelgames.aozarab";
            }else if(loginChanel.equalsIgnoreCase(ChannelUtil.camel_ios)) {
            	bundleId = "com.camelgames.aoz";
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.write(playerId.getBytes(StandardCharsets.UTF_8));
            baos.write(bundleId.getBytes(StandardCharsets.UTF_8));
            baos.write(ByteBuffer.allocate(Long.BYTES).order(ByteOrder.BIG_ENDIAN).putLong(timestamp).array());
            byte[] saltData = Base64.getDecoder().decode(salt);
            baos.write(saltData);
            byte[] data = baos.toByteArray();

            PublicKey publicKey = getAppgcKey(publicKeyUrl, log);
            byte[] signatureData = Base64.getDecoder().decode(signature);
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(publicKey);
            sig.update(data);
            if (sig.verify(signatureData)) {
                channelUserId = playerId;
                verify = true;
            }
            log.append("PlatformBind appgc succ userId=" + userId + ", token=" + token + ", channelUserId=" + channelUserId + ", bundleId=" + bundleId + ",PublicKeyUrl=" + publicKeyUrl
                    + ", Signature=" + signature + ", Salt=" + salt + ", Timestamp=" + timestamp + ", PlayerId=" + playerId + ", sigVerify=" + verify + "\r\n");
        } catch (Exception e) {
            log.append("PlatformBind appgc fail userId=" + userId + ", token=" + token + ", error=" + e.getMessage() + "\r\n");
        }
        return channelUserId;
    }

    public static void loadAppgcKey(String specifyUrl, StringBuilder log) {
        Set<String> urls = new HashSet<String>();
        if (specifyUrl == null) { // load当前所有的url对应的PublicKey
            urls.add("https://static.gc.apple.com/public-key/gc-prod-7.cer");
            urls.addAll(appgcMap.keySet());
        } else { // load指定的url对应的PublicKey
            urls.add(specifyUrl);
        }

        for (String url : urls) {
            HttpsURLConnection con = null;
            InputStream is = null;
            try {
                con = (HttpsURLConnection) new URL(url).openConnection();
                is = con.getInputStream();
                CertificateFactory f = CertificateFactory.getInstance("X.509");
                appgcMap.put(url, f.generateCertificate(is).getPublicKey());
                log.append("PlatformBind loadAppgcKey succ (url=" + url + ", new_kids=" + getKids() + ");");
            } catch (Exception e) {
                log.append("PlatformBind loadAppgcKey fail (url=" + url + ", old_kids=" + getKids() + ", error=" + e.getMessage() + ");");
            } finally {
                if (is != null) {
                    try {
                        is.close();
                    } catch (IOException e) {
                        log.append("PlatformBind loadAppgcKey fail (url=" + url + ", old_kids=" + getKids() + ", error=close inputStream);");
                    }
                }
                if (con != null) {
                    con.disconnect();
                }
            }
        }
    }

    private static String getKids() {
        String kids = "";
        for (String s : appgcMap.keySet()) {
            kids += s + ",";
        }
        return kids;
    }

}
