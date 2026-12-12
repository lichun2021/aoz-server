package com.camelgames.doomsdayserver.platformbind.channel;

import java.math.BigInteger;
import java.net.URL;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SigningKeyResolver;

public class PlatformBindAPPSI {

    private static ConcurrentHashMap<String, PublicKey> appsiMap = new ConcurrentHashMap<String, PublicKey>();

    private static PublicKey getAppsiKey(String kid, StringBuilder log) {
        if (!appsiMap.containsKey(kid)) {
            loadAppsiKey(log);
        }
        return appsiMap.get(kid);
    }

    public static String appsi(long userId, String identityToken, StringBuilder log) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(identityToken)) {
            return channelUserId;
        }
        String audience = "";
        String issuer = "";
        Date expiration = null;
        String nonce = "";
        try {
            SigningKeyResolver resolver = new SigningKeyResolver() {
                @Override
                public Key resolveSigningKey(JwsHeader header, String plaintext) {
                    return getAppsiKey(header.getKeyId(), log);
                }

                @Override
                public Key resolveSigningKey(JwsHeader header, Claims claims) {
                    return getAppsiKey(header.getKeyId(), log);
                }
            };
            Jws<Claims> jws = Jwts.parserBuilder().setSigningKeyResolver(resolver).build().parseClaimsJws(identityToken); // 这一步不抛异常就表明是过了苹果的签名校验

            // 返回的是packageName，例如 com.camelgames.aoz-debuglz4，需要做检查
            audience = jws.getBody().getAudience();

            // 固定返回 https://appleid.apple.com,需要做检查
            issuer = jws.getBody().getIssuer();

            // 过期时间
            expiration = jws.getBody().getExpiration();

            // 自定义的nonce，我建议是userId+ "=="+当前utc的秒数
            nonce = jws.getBody().get("nonce").toString();

            // 经过上面若干步骤检验通过以后，获取到的玩家的appleId
            channelUserId = jws.getBody().getSubject();

            log.append("PlatformBind appsi succ userId=" + userId + ", token=" + identityToken + ", channelUserId=" + channelUserId + ", audience=" + audience + ", issuer=" + issuer + ", expiration="
                    + expiration + ", nonce=" + nonce + "\r\n");
        } catch (Exception e) { // (5)
            log.append("PlatformBind appsi fail userId=" + userId + ", token=" + identityToken + ", error=" + e.getMessage() + "\r\n");
        }
        return channelUserId;
    }

    public static void loadAppsiKey(StringBuilder log) {
        String url = "https://appleid.apple.com/auth/keys";
        try {
            Map<String, Object> mm = new ObjectMapper().readValue(new URL(url), Map.class);
            List<Map<String, String>> keys = (List<Map<String, String>>) mm.get("keys");

            ConcurrentHashMap<String, PublicKey> newAppsiMap = new ConcurrentHashMap<String, PublicKey>();
            for (Map<String, String> keyConfig : keys) {
                String N = keyConfig.get("n");
                String E = keyConfig.get("e");
                byte[] nBytes = Base64.getUrlDecoder().decode(N);
                byte[] eBytes = Base64.getUrlDecoder().decode(E);

                BigInteger n = new BigInteger(1, nBytes);
                BigInteger e = new BigInteger(1, eBytes);

                RSAPublicKeySpec publicKeySpec = new RSAPublicKeySpec(n, e);
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                newAppsiMap.put(keyConfig.get("kid"), keyFactory.generatePublic(publicKeySpec));
            }
            appsiMap = newAppsiMap;
            log.append("PlatformBind loadAppsiKey succ (url=" + url + ", new_kids=" + getKids() + ");");
        } catch (Exception e) {
            log.append("PlatformBind loadAppsiKey fail (url=" + url + ", old_kids=" + getKids() + ", error=" + e.getMessage() + ");");
        }
    }

    private static String getKids() {
        String kids = "";
        for (String s : appsiMap.keySet()) {
            kids += s + ",";
        }
        return kids;
    }

}
